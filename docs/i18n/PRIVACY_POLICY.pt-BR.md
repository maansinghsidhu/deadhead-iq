# Política de Privacidade — DeadheadIQ

**Data de Vigência:** 27 de dezembro de 2026  
**Desenvolvedor:** Northfield Software LTD (`Maani Singh`)  
**Endereço Comercial Registrado:** 89 Queens Head Road, Birmingham, UK  
**E-mail de Contato:** maanindersinghsidhu@gmail.com  
**URL da Política Web:** https://maansinghsidhu.github.io/northfield-software-ltd/privacy-policy.html#deadhead-iq

## 1. Funcionamento Offline e Sem Conta Obrigatória
O DeadheadIQ (`com.northfield.deadheadiq`) funciona inteiramente offline sem necessidade de cadastro obrigatório. Cálculos de frete, perfis de custo do caminhão, cotações salvas e livros IFTA trimestrais são armazenados localmente no seu dispositivo via Room/DataStore.

## 2. Permissões e Manipulação de Mídia
- **Zero Permissões Sensíveis:** O DeadheadIQ não solicita localização, câmera, contatos, microfone ou acesso amplo ao armazenamento.
- **Seletor de Documentos e Fotos:** Quando você opta por escanear um PDF de rate-con ou uma foto de recibo de diesel, o seletor do sistema Android concede acesso temporário de leitura estritamente ao arquivo selecionado.

## 3. Login com Google Opcional, Sincronização em Nuvem e Recursos de IA Gemini (Pro)
- **Google Sign-In e Firestore Opcionais:** Apenas se você fizer login explicitamente com o Google nas Configurações, o DeadheadIQ usará o Firebase Authentication (`deadhead-iq-6blxc`) e o Cloud Firestore (`deadhead-iq`) para sincronizar suas cotações e paradas IFTA entre seus dispositivos. Você pode sair a qualquer momento e continuar usando o app offline.
- **Extração IA de Rate-Con e Recibos:** Apenas quando você toca em **Escanear PDF** ou **Escanear Foto** (Pro), o documento selecionado é processado via Firebase AI Logic (`gemini-2.5-flash`) para extrair milhas, valor do frete, galões, código do estado e preço do diesel.

## 4. Compras e Faturamento
Assinaturas e atualizações vitalícias no aplicativo (`deadheadiq_pro_monthly`, `deadheadiq_pro_yearly`, `deadheadiq_pro_lifetime`) são processadas exclusivamente pelo Google Play Billing. O DeadheadIQ não coleta nem armazena números de cartões de pagamento.

## 5. Exportações e Seu Controle
Arquivos CSV IFTA, relatórios em PDF para contadores e backups JSON são criados apenas quando você toca em Exportar e são compartilhados exclusivamente através do destino Android selecionado. Você pode excluir qualquer cotação ou parada salva no aplicativo, ou limpar todos os dados locais desinstalando o app.

## 6. Contato
Para dúvidas sobre privacidade ou solicitações de exclusão de dados, entre em contato com **maanindersinghsidhu@gmail.com**.
