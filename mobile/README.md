# Animalia — React Native + Expo

Front-end mobile inicial do Animalia.

## Funcionalidades do protótipo
- Explorar catálogo com busca e filtros por grupo.
- Cards e detalhes dos animais.
- Pokédex com barra de progresso.
- Registro de descobertas e pontuação XP demonstrativa.
- Perfil, nível e estatísticas.
- Navegação inferior entre telas.

## Como executar
1. Instale o Node.js LTS: https://nodejs.org/
2. Abra um terminal nesta pasta `mobile`.
3. Execute `npm install`.
4. Execute `npx expo start`.
5. Escaneie o QR Code com o Expo Go no celular; ou pressione `a` com um emulador Android aberto.

Se o celular não conectar, confirme que ambos estão na mesma rede Wi-Fi. Como alternativa, execute `npx expo start --tunnel`.

## Integração com o Java
O ZIP original contém uma aplicação Java de terminal (Maven), que usa JDBC para acessar MySQL. Ela não oferece atualmente uma API HTTP. Por isso, este app funciona em modo demonstração local: os dados de exemplo e as interações funcionam, mas não são gravados no MySQL. Para integrar de verdade, será necessário criar endpoints REST no Java (por exemplo, com Spring Boot) para autenticação, catálogo, Pokédex, observações, histórico e conquistas.
