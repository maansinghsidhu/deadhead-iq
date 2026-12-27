# DeadheadIQ — Terminal de Cálculo de RPM por Milha e Despacho IFTA

**Conheça seu RPM real vazio antes de fechar o frete.**

O DeadheadIQ (`com.northfield.deadheadiq`) é uma calculadora de rentabilidade de fretes offline, solucionador de contrapropostas para agenciadores (brokers) e livro trimestral de impostos de combustíveis IFTA para motoristas autônomos (owner-operators), motoristas de hotshot e cegonheiros.

## Destaques

- **Motor RPM Tudo Incluso & Vazio (Deadhead):** Calcula lucro líquido, CPM de equilíbrio, RPM real tudo incluso, queima de combustível, custos fixos diários, taxas de factoring e lumper/pedágios offline sem exigência de cadastro.
- **Tacômetro de Lucro Interativo (`Canvas`):** Tacômetro de lucro em arco dividido ao vivo comparando o CPM de equilíbrio versus o RPM oferecido com um ponteiro ajustável de contraproposta.
- **Livro Trimestral IFTA por Estado:** Rastreia quilometragem estadual e paradas de diesel com matemática de alíquotas IFTA embutida e exportação CSV compatível com planilhas.
- **Widget de Tela Inicial:** Exibe o RPM dos últimos 7 dias, piso CPM de equilíbrio e um atalho de toque único para `+ Reg. Combustível`.
- **Nível Pro (Google Play Billing v8):** Leitor multimodal de confirmação de frete (rate-con) e recibos de diesel com Gemini 2.5 Flash, pacote de PDF + CSV IFTA e P&L pronto para contador, análise plurianual de rentabilidade de rotas, perfis de custo personalizados e sincronização opcional em nuvem via Google Sign-In e Firestore.

## Compilação e Verificação

```bash
./gradlew spotlessCheck detekt lintDebug testDebugUnitTest
./gradlew assembleRelease
```

## Privacidade e Licença

- **Zero permissões sensíveis em tempo de execução** — utiliza apenas o seletor nativo de fotos e documentos do Android.
- **Política de Privacidade:** https://maansinghsidhu.github.io/northfield-software-ltd/privacy-policy.html#deadhead-iq
- **Licença:** Apache-2.0 (`LICENSE`)
