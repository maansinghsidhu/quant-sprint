# QuantSprint (`quant-sprint`)

アプリ #21 / 150 · パッケージID: `com.northfield.quantsprint`

QuantSprintは、ケース面接、トレーディングデスク、定量的マスターのために設計された、遅延のないコンサルティング暗算スピードドリル、パーセンテージデルタ計算機、および構造化されたフェルミ推定マーケットサイジングスタジオです。

## アーキテクチャとビジュアルアイデンティティ
- **デザインアーキタイプ:** スイス金融ターミナル（メインアクセント `#0066FF`、セカンダリアクセント `#00B87C`、ライトサーフェス `#F7F8FA`、ダークサーフェス `#0C1117`）。
- **タイポグラフィ:** Space Grotesk + JetBrains Mono（すべての算術メトリクスとタイマーで `tnum` 表形式数字を有効化）。
- **キーパッドとテレメトリ:** 質問ごとのリアルタイムの遅延スパークラインを備えた、カスタムの触覚ゼロ遅延テンキーパッド。
- **ネイティブAndroidスーパーパワー:** Glance 2×2 ホーム画面デイリー60秒スプリントウィジェット＆ランチャーショートカット。

## コアモジュール
1. **クロームレス・ラピッドファイヤー・キーパッドアリーナ:** Zetamac算術、パーセンテージデルタ（`Δ%`）、複利成長（`CAGR` ＆ 72の法則）、および `L1`〜`L4` の適応難易度レベルにわたる分数からパーセンテージへのドリル。
2. **フェルミサイジングツリーワークベンチ:** 自動単位代数検証とインタラクティブなファクターノードダイアグラムを備えたトップダウンおよびボトムアップの市場推定ワークブック。
3. **量子ラボ＆AIコーチ:** 演算×難易度の遅延ヒートマップ、Gemini `2.5-flash` 業界ケースプロンプトジェネレーター＆ボトルネックコーチ、CSV/TSV/PDF/JSONエクスポート。
4. **クラウド同期とPlay Billing v8:** オプションのGoogle Credential Managerサインイン、テナントスコープのFirebase Auth（`quant-sprint-4ftto`）＋名前付きCloud Firestore（`quant-sprint`）、およびPlay Billing（`quantsprint_pro_monthly`、`quantsprint_pro_yearly`、`quantsprint_pro_lifetime`）。

## プライバシー保証
- 広告ゼロ、行動トラッカーゼロ、強制ログインゼロ、機密ランタイム権限ゼロ。
- 完全なプライバシーポリシー: [PRIVACY_POLICY.md](PRIVACY_POLICY.md) · [ウェブポリシー](https://maansinghsidhu.github.io/northfield-software-ltd/privacy-policy.html#quant-sprint)

## ビルド
```bash
./gradlew assembleDebug
```

---
© 2026 Northfield Software LTD. All rights reserved.
