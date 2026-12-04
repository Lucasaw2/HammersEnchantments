#!/bin/sh
# Turns the frames recorded by `./gradlew runRecordClips` (runs/clips/clips/<clip>/f0000.png ...) into GIFs in
# docs/gifs/. Needs ffmpeg. Run from the repository root.
# GIFs over ~1.9 MB also get a lighter <name>_small.gif copy: the CurseForge gallery refuses images over 2 MB.
set -e
WIDTH=${WIDTH:-600}
FPS=${FPS:-15}
mkdir -p docs/gifs

gif() { # frames-dir output width fps colors dither
    ffmpeg -y -loglevel error -framerate 20 -i "$1/f%04d.png" \
        -vf "fps=$4,scale=$3:-1:flags=lanczos,split[a][b];[a]palettegen=max_colors=$5:stats_mode=diff[p];[b][p]paletteuse=dither=$6:diff_mode=rectangle" \
        -loop 0 "$2"
    echo "$2 $(du -k "$2" | cut -f1) KB"
}

for dir in runs/clips/clips/*/; do
    name=$(basename "$dir")
    gif "$dir" "docs/gifs/$name.gif" "$WIDTH" "$FPS" 256 bayer:bayer_scale=5
    if [ "$(wc -c < "docs/gifs/$name.gif")" -gt 1900000 ]; then
        gif "$dir" "docs/gifs/${name}_small.gif" 480 12 160 none
    fi
done
