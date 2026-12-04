#!/bin/sh
# Turns the frames recorded by `./gradlew runRecordClips` (runs/clips/clips/<clip>/f0000.png ...) into GIFs in
# docs/gifs/. Needs ffmpeg. Run from the repository root.
set -e
WIDTH=${WIDTH:-600}
FPS=${FPS:-15}
mkdir -p docs/gifs
for dir in runs/clips/clips/*/; do
    name=$(basename "$dir")
    ffmpeg -y -loglevel error -framerate 20 -i "$dir/f%04d.png" \
        -vf "fps=${FPS},scale=${WIDTH}:-1:flags=lanczos,split[a][b];[a]palettegen=max_colors=256:stats_mode=diff[p];[b][p]paletteuse=dither=bayer:bayer_scale=5:diff_mode=rectangle" \
        -loop 0 "docs/gifs/$name.gif"
    echo "docs/gifs/$name.gif $(du -k "docs/gifs/$name.gif" | cut -f1) KB"
done
