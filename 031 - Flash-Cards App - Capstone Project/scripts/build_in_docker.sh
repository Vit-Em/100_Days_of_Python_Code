#!/bin/bash

# Exit on error
set -e

# Get the current user's ID and Group ID to prevent permission issues
USER_ID=$(id -u)
GROUP_ID=$(id -g)

echo "--- Building Docker Image ---"
# Build the image, passing the user ID so files inside are owned by you
docker build -t flashcards-builder \
    --build-arg USER_ID=$USER_ID \
    --build-arg GROUP_ID=$GROUP_ID \
    .

echo "--- Running Buildozer in Docker ---"
# Run the container
# -v $(pwd):/home/user/host: Map current directory to inside container
# -v buildozer_cache:/home/user/.buildozer: Create a persistent volume for the SDK (avoids re-downloading every time)
docker run --rm -it \
    -v "$(pwd)":/home/user/host \
    -v flashcards_build_cache:/home/user/.buildozer \
    flashcards-builder \
    /bin/bash -c "sudo chown -R user:user /home/user/.buildozer && \
                  export CFLAGS='-DANDROID' && \
                  export LDFLAGS='' && \
                  export C_INCLUDE_PATH='' && \
                  export CPLUS_INCLUDE_PATH='' && \
                  buildozer android clean && \
                  buildozer android debug"

echo "--- Build Complete ---"
echo "Check the 'bin/' directory for your APK."
