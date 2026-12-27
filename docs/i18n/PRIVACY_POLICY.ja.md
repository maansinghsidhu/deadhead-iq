# プライバシーポリシー — DeadheadIQ (Japanese)

**発効日:** 2026年12月27日  
**開発者:** Northfield Software LTD (`Maani Singh`)  
**登録事業者住所:** 89 Queens Head Road, Birmingham, UK  
**連絡先メールアドレス:** maanindersinghsidhu@gmail.com  
**WebポリシーURL:** https://maansinghsidhu.github.io/northfield-software-ltd/privacy-policy.html#deadhead-iq

## 1. オフラインファースト &amp; アカウント登録不要
DeadheadIQ (`com.northfield.deadheadiq`) は、強制的なサインアップウォールなしで完全にオフラインで動作します。積荷計算、トラックコストプロファイル、保存済み見積、四半期 IFTA 燃料税台帳は、お使いのデバイス上の Room / DataStore ストレージにローカルに保存されます。

## 2. 権限とメディアの取り扱い
- **機密ランタイム権限ゼロ:** DeadheadIQ は、位置情報、カメラ、連絡先、マイク、または広範なストレージ権限を要求しません。
- **ドキュメント &amp; 写真ピッカー:** 運送契約書 PDF や給油レシートの写真のスキャンを選択した場合、Android のシステムピッカーにより、選択したファイルへの一時的な読み取りアクセスのみが付与されます。

## 3. オプションの Google サインイン、クラウド同期 &amp; Gemini AI 機能 (Pro)
- **オプションの Google サインイン &amp; Firestore 同期:** 設定画面で明示的に Google サインインを行った場合にのみ、DeadheadIQ は Firebase Authentication (`deadhead-iq-6blxc`) および Cloud Firestore (`deadhead-iq`) を使用して、積荷見積と IFTA 給油記録をデバイス間で同期します。いつでもサインアウトしてオフラインでアプリの利用を継続できます。
- **AI レートコン &amp; レシート抽出:** 「**PDFスキャン**」または「**写真スキャン**」をタップした場合にのみ (Pro)、選択されたドキュメントが Firebase AI Logic (`gemini-2.5-flash`) を通じて処理され、マイル数、ラインホール運賃、ガロン数、州コード、軽油単価が抽出されます。

## 4. 購入と課金
アプリ内サブスクリプションおよび買い切りアップグレード (`deadheadiq_pro_monthly`, `deadheadiq_pro_yearly`, `deadheadiq_pro_lifetime`) は、Google Play Billing によって排他的に処理されます。DeadheadIQ は決済カード番号を収集または保存しません。

## 5. エクスポートとユーザーによる管理
IFTA CSV ファイル、税理士用 PDF レポート、JSON バックアップは、「出力」をタップした場合にのみ作成され、選択した Android ターゲットを介してのみ共有されます。アプリ内の保存済み積荷見積や給油記録の削除、またはアプリのアンインストールによるローカルデータの完全消去が可能です。

## 6. お問い合わせ
プライバシーに関するご質問やデータ削除のご依頼は、**maanindersinghsidhu@gmail.com** までご連絡ください。
