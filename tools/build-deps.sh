#!/usr/bin/env bash
# Rebuild the pinned hard-dependency jars into localdeps/local/ (the maven-layout
# repo build.gradle consumes) from the sibling repos' 1.20.1 branches, without
# disturbing their working checkouts (uses worktrees). Re-run when bumping a dep.
set -euo pipefail

JAVA17="${JAVA17:-/usr/lib/jvm/java-17-openjdk}"
GH="${GH:-$HOME/Documents/GitHub}"
DEP="$GH/.ld-depbuild"
# Local Maven-layout repo consumed by build.gradle (group 'local'); fg.deobf needs this.
REPO="$(cd "$(dirname "$0")/.." && pwd)/localdeps/local"
mkdir -p "$DEP" "$REPO"

build() {
  local repo="$1" ref="$2" wt="$3" name="$4" version="$5"
  git -C "$GH/$repo" worktree add -f "$DEP/$wt" "$ref" >/dev/null 2>&1 || true
  chmod +x "$DEP/$wt/gradlew"
  ( cd "$DEP/$wt" && JAVA_HOME="$JAVA17" sh ./gradlew build -x test --console=plain \
      -Dorg.gradle.java.home="$JAVA17" )
  local jar; jar=$(ls "$DEP/$wt/build/libs/"*.jar | grep -Ev 'sources|javadoc|api|shadow|slim|dev' | head -1)
  mkdir -p "$REPO/$name/$version"
  cp "$jar" "$REPO/$name/$version/$name-$version.jar"
  echo "staged $REPO/$name/$version/$name-$version.jar  <-  $jar"
}

build LycanitesMobs   origin/1.20.1-dev lycanites-1201 lycanitesmobs   0.0.9-alpha
build FarmersDelight  origin/1.20       fd-120         farmersdelight  1.3.2
echo "Done. Run ./gradlew --refresh-dependencies build to pick up changes."
