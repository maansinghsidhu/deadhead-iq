# DeadheadIQ — 運行収益タコメーター &amp; IFTA配車ターミナル (Japanese)

**積荷を請け負う前に、真の回送 RPM (All-In RPM) を正確に把握する。**

DeadheadIQ (`com.northfield.deadheadiq`) は、独立系オーナーズ・オペレーター、ホットショットドライバー、カーホーラー向けの、オフラインファーストの積荷利益計算機、仲介業者カウンターオファー算出機、四半期 IFTA 燃料税台帳アプリです。

## 主な特徴

- **真のオールイン RPM &amp; 回送エンジン:** ネット利益、損益分岐点 CPM、実効オールイン RPM、燃料消費、一日固定費、ファクタリング手数料、荷役・通行料をインターネット接続不要でオフライン計算。
- **インタラクティブ収益タコメーター (`Canvas`):** 損益分岐点 CPM と提示されたオールイン RPM を比較するライブ分割円弧収益タコメーター。仲介業者への交渉用ニードルをドラッグして調整可能。
- **四半期 IFTA 州別税金台帳:** 州別走行マイルと軽油給油記録を、内蔵の IFTA 税率差額計算機能およびフォーマット安全な CSV 出力とともに管理。
- **ホーム画面グラスウィジェット:** 直近 7 日間のオールイン RPM、損益分岐点 CPM 下限、ワンタップの「`+ 給油記録`」ショートカットを表示。
- **Pro 版 (Google Play Billing v8):** Gemini 2.5 Flash 運送契約書 &amp; 軽油レシートマルチモーダル OCR パーサー、税理士対応四半期 IFTA &amp; 損益 PDF + CSV バンドル、無制限の複数年レーン収益性分析、カスタムトラック CPM プリセット、オプションの Google サインイン + Firestore クラウド同期。

## ビルド &amp; 検証

```bash
./gradlew spotlessCheck detekt lintDebug testDebugUnitTest
./gradlew assembleRelease
```

## プライバシー &amp; ライセンス

- **機密ランタイム権限ゼロ** — Android の写真/ドキュメントピッカーのみを使用。
- **プライバシーポリシー:** https://maansinghsidhu.github.io/northfield-software-ltd/privacy-policy.html#deadhead-iq
- **ライセンス:** Apache-2.0 (`LICENSE`)
