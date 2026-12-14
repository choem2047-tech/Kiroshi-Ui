# Kiroshi Optics HUD (`kiroshihud`) — Minecraft 26.4 Fabric (v2)

사이버펑크 2077의 **키로시 광학 임플란트(Kiroshi Optics v2.13) HUD**를 마인크래프트 **26.4 공식 Fabric API** (`GuiGraphicsExtractor`, `HudElementRegistry`, `KeyMappingHelper`) 기준으로 재구축한 클라이언트 모드입니다.

## v2 (26.4 공식 API) 주요 변경점
- `GuiGraphics` → `GuiGraphicsExtractor` (`text()`, `item()`, `guiWidth()`, `guiHeight()`) 전면 교체
- `GuiMixin` 제거 → `HudElementRegistry` + `VanillaHudElements` 공식 API로 바닐라 HUD 대체
- `GLFW` 제거 → 26.4 SDL `KeyMappingHelper` + `InputConstants.O` 공식 키 바인딩 등록 (조작 설정에서 변경 가능)
- `Screen.extractRenderState()`, `mc.gui.screen()`, `mc.gui.setScreen()`, `mc.gui.hud.isHidden()`, `level.getOverworldClockTime()`, `Math.clamp()` 적용
- `build.gradle`에서 Fabric 공식 Maven 메타데이터를 조회해 최신 `26.4` Fabric API 버전을 자동 매칭

## GitHub Actions 빌드 방법
1. 기존 저장소의 `src` 폴더와 구버전 `gradle.properties`, `build.gradle`을 정리한 뒤 이 ZIP의 내용물(`.github` 제외)을 업로드합니다.
   (이미 `.github/workflows/build.yml`이 저장소에 있으면 그대로 두면 됩니다.)
2. **Actions** 탭에서 `Build KiroshiHUD Fabric Mod (26.4)` 완료 후 **`KiroshiHUD-26.4-JAR`** 아티팩트를 다운로드합니다.
3. 압축 안의 `KiroshiHUD-26.4-1.0.0.jar` (`-sources` 제외)을 마인크래프트 26.4 Fabric `mods` 폴더에 넣습니다.
