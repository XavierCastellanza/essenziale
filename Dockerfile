FROM ubuntu:24.04

ARG ANDROID_CMDLINE_TOOLS_SHA256=4e4c464f145a7512b57d088ac6c278c03c9eea610886b35a5e0804e74eedf583

ENV DEBIAN_FRONTEND=noninteractive \
    ANDROID_HOME=/opt/android-sdk \
    ANDROID_SDK_ROOT=/opt/android-sdk \
    JAVA_HOME=/usr/lib/jvm/java-17-openjdk-amd64 \
    PATH=/opt/venv/bin:/opt/jadx/bin:/tools/apache-maven-3.9.9/bin:/opt/android-sdk/cmdline-tools/latest/bin:/opt/android-sdk/platform-tools:/opt/android-sdk/build-tools/37.0.0:/usr/lib/jvm/java-17-openjdk-amd64/bin:/usr/local/sbin:/usr/local/bin:/usr/sbin:/usr/bin:/sbin:/bin

RUN apt-get update && apt-get install -y --no-install-recommends \
      bash ca-certificates curl file git jq maven openjdk-17-jdk-headless \
      python3 python3-venv ripgrep unzip zip && \
    rm -rf /var/lib/apt/lists/*

RUN mkdir -p "${ANDROID_HOME}/cmdline-tools" /tmp/android-tools && \
    curl -fsSL https://dl.google.com/android/repository/commandlinetools-linux-15859902_latest.zip \
      -o /tmp/android-tools/commandlinetools.zip && \
    echo "${ANDROID_CMDLINE_TOOLS_SHA256}  /tmp/android-tools/commandlinetools.zip" | sha256sum -c - && \
    unzip -q /tmp/android-tools/commandlinetools.zip -d /tmp/android-tools && \
    mv /tmp/android-tools/cmdline-tools "${ANDROID_HOME}/cmdline-tools/latest" && \
    yes | sdkmanager --sdk_root="${ANDROID_HOME}" --licenses >/dev/null && \
    sdkmanager --sdk_root="${ANDROID_HOME}" \
      "platform-tools" "platforms;android-36" "build-tools;37.0.0" && \
    rm -rf /tmp/android-tools

RUN mkdir -p /tools/sdk /tools/platform && \
    curl -fsSL https://archive.apache.org/dist/maven/maven-3/3.9.9/binaries/apache-maven-3.9.9-bin.tar.gz -o /tmp/apache-maven-3.9.9.tar.gz && \
    curl -fsSL https://archive.apache.org/dist/maven/maven-3/3.9.9/binaries/apache-maven-3.9.9-bin.tar.gz.sha512 -o /tmp/apache-maven-3.9.9.tar.gz.sha512 && \
    echo "$(awk '{print $1}' /tmp/apache-maven-3.9.9.tar.gz.sha512)  /tmp/apache-maven-3.9.9.tar.gz" | sha512sum -c - && \
    tar -xzf /tmp/apache-maven-3.9.9.tar.gz -C /tools && rm /tmp/apache-maven-3.9.9.tar.gz /tmp/apache-maven-3.9.9.tar.gz.sha512 && \
    ln -s "${ANDROID_HOME}/build-tools/37.0.0" /tools/sdk/android-37.0 && \
    ln -s "${ANDROID_HOME}/platforms/android-36" /tools/platform/android-36 && \
    curl -fsSL https://repo.maven.apache.org/maven2/org/eclipse/jdt/ecj/3.42.0/ecj-3.42.0.jar -o /tools/ecj.jar && \
    curl -fsSL https://repo.maven.apache.org/maven2/org/smali/dexlib2/2.5.2/dexlib2-2.5.2.jar -o /tools/dexlib2.jar && \
    curl -fsSL https://repo.maven.apache.org/maven2/com/google/guava/guava/27.1-android/guava-27.1-android.jar -o /tools/guava.jar && \
    curl -fsSL https://repo.maven.apache.org/maven2/com/google/code/findbugs/jsr305/3.0.2/jsr305-3.0.2.jar -o /tools/jsr305.jar


WORKDIR /workspace
CMD ["python3", "build.py", "--help"]
