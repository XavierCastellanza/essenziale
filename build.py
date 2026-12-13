#!/usr/bin/env python3
"""Rebuild Essenziale's settings and embedded extension against a supplied APK."""
from __future__ import annotations
import argparse
import base64
import hashlib
import json
from pathlib import Path
import struct
import subprocess
import zipfile

ROOT = Path(__file__).resolve().parent
WORK = ROOT / '.build'
ASSETS = ('background.js', 'content.js', 'manifest.json', 'popup.html', 'popup.js')
DEX_CP = '/tools/dexlib2.jar:/tools/guava.jar:/tools/jsr305.jar'

def run(*args):
    subprocess.run([str(x) for x in args], check=True, cwd=ROOT)

def generate_loader():
    entries = []
    for name in ASSETS:
        value = base64.b64encode((ROOT / name).read_bytes()).decode('ascii')
        chunks = [json.dumps(value[i:i + 76]) for i in range(0, len(value), 76)]
        entries.append('        {' + json.dumps(name) + ', ' + ' +\n                '.join(chunks) + '}')
    template = (ROOT / 'RobewareAdblock.java.in').read_text(encoding='utf-8')
    target = WORK / 'generated/org/essenziale/runtime/RobewareAdblock.java'
    target.parent.mkdir(parents=True, exist_ok=True)
    target.write_text(template.replace('@@FILES@@', ',\n'.join(entries)), encoding='utf-8')
    return target

def package(base, old_version, new_version, merged):
    output = ROOT / f'dist/Essenziale-v{new_version}-unsigned.apk'
    modified = {'classes5.dex', 'AndroidManifest.xml'} | {'assets/robeware/' + n for n in ASSETS}
    seen = set()
    with zipfile.ZipFile(base) as src, zipfile.ZipFile(output, 'w', allowZip64=True) as dst:
        for info in src.infolist():
            upper = info.filename.upper()
            if upper.startswith('META-INF/') and upper.endswith(('.RSA', '.SF', '.MF', '.DSA', '.EC')):
                continue
            data = src.read(info.filename)
            if info.filename == 'classes5.dex':
                data = merged.read_bytes()
            elif info.filename == 'AndroidManifest.xml':
                old = f'153.0.8010.37-essenziale.{old_version}'
                new = f'153.0.8010.37-essenziale.{new_version}'
                pairs = [(old.encode(enc), new.encode(enc)) for enc in ('utf-8', 'utf-16le')]
                if sum(data.count(before) for before, _ in pairs) != 1:
                    raise ValueError('Unexpected base version in binary manifest')
                for before, after in pairs:
                    data = data.replace(before, after)
                before, after = struct.pack('<I', 801003701 + old_version), struct.pack('<I', 801003701 + new_version)
                if data.count(before) != 1:
                    raise ValueError('Unexpected versionCode in binary manifest')
                data = data.replace(before, after)
            elif info.filename.startswith('assets/robeware/') and info.filename.split('/')[-1] in ASSETS:
                data = (ROOT / info.filename.split('/')[-1]).read_bytes()
            if info.filename in modified:
                seen.add(info.filename)
            dst.writestr(info, data)
    if seen != modified:
        raise ValueError(f'Missing expected APK entries: {modified - seen}')
    with zipfile.ZipFile(output) as final, zipfile.ZipFile(base) as original:
        if final.testzip() is not None:
            raise ValueError('Invalid output APK ZIP')
        for name in final.namelist():
            if name not in modified and final.read(name) != original.read(name):
                raise ValueError(f'Unexpected APK change: {name}')
    return output

def main():
    parser = argparse.ArgumentParser(description=__doc__)
    parser.add_argument('--base', required=True, type=Path)
    parser.add_argument('--base-version', type=int, default=50)
    parser.add_argument('--version', type=int, default=51)
    parser.add_argument('--keystore', type=Path)
    parser.add_argument('--alias', default='essenziale')
    parser.add_argument('--ks-pass-file', type=Path)
    args = parser.parse_args()
    if len(str(args.base_version)) != len(str(args.version)):
        parser.error('Base and target version must have the same number of digits')
    if bool(args.keystore) != bool(args.ks_pass_file):
        parser.error('--keystore and --ks-pass-file must be supplied together')
    WORK.mkdir(exist_ok=True)
    (ROOT / 'dist').mkdir(exist_ok=True)
    for directory in ('classes', 'dex-settings', 'dex-loader', 'merge'):
        (WORK / directory).mkdir(exist_ok=True)
    with zipfile.ZipFile(args.base) as apk:
        (WORK / 'base.dex').write_bytes(apk.read('classes5.dex'))
    source_files = sorted(ROOT.glob('Settings*.java'))
    stub = WORK / 'stubs/ExtraHomeSites.java'
    stub.parent.mkdir(exist_ok=True)
    stub.write_text((ROOT / 'ExtraHomeSites.stub.java.in').read_text(encoding='utf-8'), encoding='utf-8')
    run('java', '-jar', '/tools/ecj.jar', '-encoding', 'UTF-8', '-source', '8', '-target', '8',
        '-proc:none', '-nowarn', '-cp', '/opt/android-sdk/platforms/android-36/android.jar',
        '-d', WORK / 'classes', stub, *source_files, generate_loader())
    classes = WORK / 'classes/org/essenziale/runtime'
    run('d8', '--min-api', '29', '--output', WORK / 'dex-settings', *sorted(classes.glob('Settings*.class')))
    run('d8', '--min-api', '29', '--output', WORK / 'dex-loader', classes / 'RobewareAdblock.class')
    run('javac', '-cp', DEX_CP, '-d', WORK / 'merge', ROOT / 'MergeSettings.java', ROOT / 'MergeBurnwalls.java')
    run('java', '-cp', f'{WORK / "merge"}:{DEX_CP}', 'MergeSettings', WORK / 'base.dex',
        WORK / 'dex-settings/classes.dex', WORK / 'settings.dex')
    run('java', '-cp', f'{WORK / "merge"}:{DEX_CP}', 'MergeBurnwalls', WORK / 'settings.dex',
        WORK / 'dex-loader/classes.dex', WORK / 'merged.dex')
    unsigned = package(args.base, args.base_version, args.version, WORK / 'merged.dex')
    aligned = ROOT / f'dist/Essenziale-v{args.version}-aligned.apk'
    run('zipalign', '-P', '16', '-f', '4', unsigned, aligned)
    result = aligned
    if args.keystore:
        result = ROOT / f'dist/Essenziale-v{args.version}.apk'
        run('apksigner', 'sign', '--ks', args.keystore, '--ks-type', 'PKCS12', '--ks-key-alias', args.alias,
            '--ks-pass', 'file:' + str(args.ks_pass_file.resolve()), '--out', result, aligned)
        run('apksigner', 'verify', result)
    digest = hashlib.sha256(result.read_bytes()).hexdigest()
    result.with_suffix('.apk.sha256').write_text(f'{digest}  {result.name}\n', encoding='ascii')
    print(f'Created {result.name} SHA256={digest}')

if __name__ == '__main__':
    main()
