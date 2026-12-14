# Animalia — execução local

## 1. Banco
Use o banco MySQL `fauna_dex` já criado no desenvolvimento. O ZIP original não continha o dump das tabelas iniciais. Se necessário, importe o dump original antes de executar `database/migrations/001_create_cards.sql` no Workbench. Não apague seu banco.

## 2. Backend
Abra o pom.xml no IntelliJ e recarregue o Maven. Use JDK 25, como no projeto original. Crie uma configuração Application para `api.AnimaliaApplication` (não Main). Configure as variáveis de ambiente:

- DB_URL=jdbc:mysql://localhost:3306/fauna_dex
- DB_USER=root
- DB_PASSWORD= sua senha local
- JWT_SECRET= um segredo aleatório de pelo menos 32 caracteres

Execute. Teste http://localhost:8080/api/health no navegador. Se tiver Maven no PATH, pode usar `mvn spring-boot:run` com as mesmas variáveis configuradas no terminal. O Main original continua disponível para demonstração no terminal.

## 3. Mobile
No PowerShell, dentro de mobile:

```powershell
npm install
npx expo install expo-image-picker
$env:EXPO_PUBLIC_API_URL="http://192.168.1.100:8080/api"
npx expo start -c
```

Substitua o IP pelo IPv4 do computador (ipconfig). Celular e computador na mesma rede; permita a porta 8080 no firewall para redes privadas. No emulador Android use http://10.0.2.2:8080/api; no simulador iOS use localhost. Não use credenciais reais em rede HTTP; esta versão é para demonstração local.

## 4. Demonstração
Abra o catálogo, crie conta ou entre, selecione um animal, escolha uma fotografia JPEG/PNG e confirme. Confira XP, Pokédex, histórico, conquistas e cartas no perfil. Saia e entre novamente para verificar persistência. A foto é salva na pasta uploads do backend e servida por URL. Não envie fotos pessoais: as URLs de fotos não exigem autenticação nesta versão local.

A identificação é manual; não existe integração de IA nesta versão. A qualidade é uma heurística de resolução (menor dimensão: 360/720/1080/1600 pixels), não uma avaliação de nitidez ou IA. Confiança fica nula. Aprovação manual de demonstração usa o fluxo de aprovação existente. Não há deploy. Não foi possível executar Maven, MySQL ou Expo no ambiente de preparação; teste local obrigatório. O código Java de negócio foi compilado com JDK 21 e um stub de BCrypt apenas para checagem de tipos; esse stub não integra o projeto.

## API
- GET /api/health, /api/animals, /api/groups, /api/animals/{id}
- POST /api/auth/register e /api/auth/login (JSON username, email, password)
- GET/PUT /api/me (PUT: username, bio)
- GET /api/pokedex, /api/pokedex/progress, /api/history?page=1, /api/achievements, /api/cards, /api/cards/statistics, /api/cards/{id}
- PUT /api/cards/{id}/favorite e /api/history/{id}/favorite (JSON favorite: true/false)
- POST /api/discoveries (multipart: animalId, photo, breedId e variantId opcionais)
- GET /api/photos/{name}

Rotas privadas: Authorization: Bearer TOKEN. A API não expõe passwordHash. Filtros avançados continuam disponíveis no terminal; o mobile apresenta uma seleção das funções. Histórico mobile mostra até 100 registros.
