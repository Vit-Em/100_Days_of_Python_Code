# Use Ubuntu 22.04 as the base image (stable and widely supported)
FROM ubuntu:22.04

# Avoid prompts from apt
ENV DEBIAN_FRONTEND=noninteractive

# Update and install system dependencies required for Buildozer and Android
# Install Buildozer, Cython, and p4a dependencies globally
# Pin Cython to 0.29.x series because Cython 3 breaks older Kivy/Pyjnius recipes
RUN apt-get update && apt-get install -y \
    python3 \
    python3-pip \
    python3-dev \
    python3-setuptools \
    git \
    zip \
    unzip \
    openjdk-17-jdk \
    autoconf \
    libtool \
    pkg-config \
    zlib1g-dev \
    libncurses5-dev \
    libncursesw5-dev \
    libtinfo5 \
    cmake \
    libffi-dev \
    libssl-dev \
    automake \
    build-essential \
    ccache \
    sudo \
    && rm -rf /var/lib/apt/lists/* && \
    pip3 install --upgrade pip && \
    pip3 install --upgrade buildozer "cython<3.0.0" appdirs colorama jinja2 sh packaging toml build setuptools

# Add user's local bin to PATH
ENV PATH="/root/.local/bin:$PATH"

# Create a non-root user 'user' and allow it to run sudo without a password
ARG USER_ID=1000
ARG GROUP_ID=1000

RUN groupadd -g ${GROUP_ID} user || true && \
    useradd -l -u ${USER_ID} -g ${GROUP_ID} -m user || true && \
    echo "user ALL=(ALL) NOPASSWD: ALL" > /etc/sudoers.d/user && \
    chmod 0440 /etc/sudoers.d/user

# Switch to the user
USER user
WORKDIR /home/user/host

# Initialize Buildozer (this downloads android-sdk etc. to /home/user/.buildozer)
# We do this dummy run to cache the SDK download in the image if possible, 
# but mostly we'll mount a cache volume to speed things up.
