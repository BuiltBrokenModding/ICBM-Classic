FROM eclipse-temurin:8-jdk-jammy

RUN apt-get update \
    && DEBIAN_FRONTEND=noninteractive apt-get install --no-install-recommends --yes \
        ca-certificates \
        fontconfig \
        ffmpeg \
        fonts-dejavu-core \
        libasound2 \
        libgl1 \
        libgl1-mesa-dri \
        libx11-6 \
        libxcursor1 \
        libxext6 \
        libxfixes3 \
        libxi6 \
        libxinerama1 \
        libxrandr2 \
        libxrender1 \
        libxss1 \
        libxtst6 \
        libxxf86vm1 \
        mesa-utils \
        x11-utils \
        xauth \
        xdotool \
        xvfb \
    && rm -rf /var/lib/apt/lists/*

RUN groupadd --gid 10001 minecraft \
    && useradd --uid 10001 --gid minecraft --create-home --shell /usr/sbin/nologin minecraft

WORKDIR /workspace
COPY --chown=minecraft:minecraft . /workspace

RUN mkdir -p /home/minecraft/.gradle .tests/client /artifacts \
    && sed -i 's/\r$//' scripts/container-entrypoint.sh \
    && chown -R minecraft:minecraft /home/minecraft/.gradle .tests /artifacts scripts

ENV LIBGL_ALWAYS_SOFTWARE=1 \
    GALLIUM_DRIVER=llvmpipe \
    DISPLAY=:99 \
    TESTKIT_SCREEN_WIDTH=1280 \
    TESTKIT_SCREEN_HEIGHT=720 \
    TESTKIT_BLOCK_OS_INPUT=false

USER minecraft

EXPOSE 9090

# The virtual display uses TESTKIT_SCREEN_WIDTH x TESTKIT_SCREEN_HEIGHT; optionally set TESTKIT_WINDOW_WIDTH and
# TESTKIT_WINDOW_HEIGHT to use a different game window size.
CMD ["sh", "scripts/container-entrypoint.sh"]