# プライバシーポリシー — QuantSprint

**発効日:** 2026年12月27日  
**発行者:** Northfield Software LTD (`maanindersinghsidhu@gmail.com`)  
**正規ポリシーURL:** https://maansinghsidhu.github.io/northfield-software-ltd/privacy-policy.html#quant-sprint

## 1. オフラインファースト＆ゼロトラッキングアーキテクチャ
QuantSprint (`com.northfield.quantsprint`) は、オフラインファーストの定量的トレーニングスタジオとして設計されています。すべてのスプリントセッション、適応難易度バケット、フェルミ市場規模推定ツリー、およびインストゥルメントの設定は、Android Room と Preferences DataStore を使用してデバイス上にローカルに保存されます。

- **サードパーティ広告ネットワークなし:** QuantSprint は広告を一切表示せず、サードパーティの広告SDKや行動アナリティクストラッカーを一切含みません。
- **機密性の高い権限ゼロ:** QuantSprint は、位置情報、カメラ、連絡先、マイク、ストレージのランタイム権限を一切要求しません。

## 2. オプションのクラウド同期（プロティア）
クラウド同期は厳密にオプションであり、デフォルトでは無効になっています：
- 設定で Google Credential Manager を使用してサインインすることを選択した場合、認証は Firebase Authentication（`tenantId: quant-sprint-4ftto`）を介して処理され、Cloud Firestore（`quant-sprint` データベース）内のオーナー権限ドキュメントに厳密に同期されます。
- いつでもサインアウトでき、アカウントなしでもコアオフラインドリルやフェルミツリーは引き続き機能します。

## 3. Gemini AI ケース＆ボトルネックコーチ（プロティア）
Quant Lab で **ケースプロンプトの生成** または **ボトルネックの診断** を明示的にタップした場合：
- **業界ケースジェネレーター:** 入力された業界ラベルのみを Firebase AI Logic（`gemini-2.5-flash`）に送信します。
- **ボトルネック診断コーチ:** 個人識別子なしの、匿名化された集計パフォーマンステレメトリ（モード、スコア、ミリ秒単位の平均レイテンシ、最も弱い操作バケット）のみを送信します。

## 4. Google Play Billing
アプリ内サブスクリプションおよびライフタイムアンロック（`quantsprint_pro_monthly`、`quantsprint_pro_yearly`、`quantsprint_pro_lifetime`）は、Google Play Billing を通じてのみ処理されます。Northfield Software LTD は、お客様の支払いカードの詳細を受け取ったり保存したりすることは一切ありません。

## 5. データのエクスポートと連絡先
CSV、TSV、PDF、または JSON を介して、いつでもローカルのドリル履歴やフェルミツリーをエクスポートまたはバックアップできます。プライバシーに関する質問やアカウントデータの削除リクエストについては、**maanindersinghsidhu@gmail.com** までお問い合わせください。
