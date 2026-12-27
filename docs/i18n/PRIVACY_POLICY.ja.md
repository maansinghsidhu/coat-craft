# プライバシーポリシー — CoatCraft

**発効日:** 2026年12月27日  
**開発者:** Northfield Software LTD (`maanindersinghsidhu@gmail.com`)  
**パッケージID:** `com.northfield.coatcraft`

## 1. ローカルファーストのプライバシー
CoatCraft は、アカウントを作成することなく 100% オフラインで動作します。ペイントインベントリ、校正されたスウォッチHEX、レイヤーレシピ、およびアーミー分隊数は、Android Room と DataStore を使用してデバイス上にローカルに保存されます。

## 2. オプションのクラウド同期と Google サインイン (Pro)
ベンチ設定内で Google サインインを選択した場合、CoatCraft は Google Credential Manager とテナント分離された Firebase Authentication (`fleet-03-maani` / `coat-craft-mu7s7`) を使用し、バックアップをアカウントIDに関連付け、Cloud Firestore (`coat-craft`) にベンチレコードを保存します。いつでもサインアウトしたり、同期を停止したりできます。

## 3. オプションのカメラと Gemini AI アドバイザー (Pro)
CoatCraft は、オプションの Gemini 2.5 Flash ペイントアドバイザー内で塗料ラックやミニチュアの参考写真を分析するために **写真を撮影** をタップした場合にのみ、`android.permission.CAMERA` 権限を要求します。写真は明示的な操作時のみ処理され、バックグラウンドで収集されたり広告に使用されたりすることはありません。

## 4. Google Play Billing
サブスクリプションと買い切り型の Pro アンロックは、Google Play Billing によって安全に処理されます。Northfield Software LTD は決済カード番号を収集または保存しません。

## 5. 連絡先とデータの削除
オプションのクラウド同期されたレコードの削除依頼やプライバシーに関する質問については、**maanindersinghsidhu@gmail.com** (`Northfield Software LTD, 89 Queens Head Road, Birmingham, UK`) までお問い合わせください。
