# QuadraFácil · Avaliação N2

Universidade Estadual de Goiás (UEG) · Bacharelado em Sistemas de Informação  
Programação Web II · Prof. Braully Rocha da Silva

Sistema de agendamento de quadras esportivas, adaptado ao documento **Avaliacao-N2.pdf** de Programação Web II. Mantém o domínio da base N1 (usuários, quadras e agendamentos) e migra Servlets/JDBC/HTML para Spring Boot/JPA e React/TypeScript.

Na N2, o sistema ganha CRUD de planos e assinaturas. Uma assinatura vincula um jogador a um plano por um período definido. Quando uma reserva é feita dentro da vigência da assinatura ativa, o sistema aplica o desconto contratado.

## Documentação para avaliação

| Documento | Conteúdo |
| --- | --- |
| [Requisitos da N2](docs/REQUISITOS-N2.md) | Correspondência entre as exigências da atividade e os arquivos que as implementam |
| [Roteiro de apresentação](docs/APRESENTACAO.md) | Demonstração de planos, assinaturas e desconto na reserva |
| [Validação](docs/VALIDACAO.md) | Resultados dos testes e condições de execução |
| [Exemplos da API](docs/API.http) | Requisições para testar os endpoints localmente |

## Executar localmente

Requisitos: Java 17+ (recomendado 21), Maven 3.6.3+ e Node 22.12+ com npm. O primeiro build precisa de internet para baixar dependências.

Terminal 1, na raiz do projeto:

```powershell
mvn spring-boot:run
```

Se o Maven não estiver no PATH, mas você tiver o NetBeans:

```powershell
powershell -ExecutionPolicy Bypass -File .\scripts\iniciar-backend.ps1
```

Terminal 2:

```powershell
cd frontend
npm ci
npm run dev
```

Abra **http://localhost:5173**. A API fica em **http://localhost:8080/api**. Não é necessário GlassFish nem criar tabelas manualmente.

O H2 persiste em `data/quadrafacil`. O banco é diferente do PostgreSQL legado; os registros antigos não são importados automaticamente. Dados demonstrativos são criados apenas quando a tabela de usuários está vazia.

| Perfil        | Usuário | Senha    |
| ------------- | ------- | -------- |
| Administrador | admin   | admin123 |
| Jogador       | joao    | senha123 |

Essas contas pertencem ao ambiente de demonstração. O cadastro público cria apenas perfil USER. Para uma nova base sem demonstração, defina SEED_DEMO=false; nesse caso, cadastre o administrador inicialmente por um procedimento controlado no banco.

## PostgreSQL opcional

Crie um banco vazio chamado `quadrafacil_n2`. Em PowerShell, no terminal do back-end:

```powershell
$env:DB_URL='jdbc:postgresql://localhost:5432/quadrafacil_n2'
$env:DB_USER='postgres'
$env:DB_PASSWORD='sua-senha-local'
mvn spring-boot:run
```

Não execute os scripts SQL da versão antiga nesta nova base. O Hibernate gera o esquema durante o desenvolvimento. Migrações versionadas devem ser adotadas antes de usar dados reais em produção.

## Executar com Docker

```powershell
Copy-Item .env.example .env
# Edite DB_PASSWORD e JWT_SECRET no .env.
docker compose up --build
```

Abra http://localhost:5173 após o back-end terminar de iniciar. O Compose sobe PostgreSQL, API e React servido pelo Nginx. Os dados e as imagens usam volumes persistentes. O Dockerfile executa os testes do back-end durante o build.

## Testes e build

```powershell
mvn clean verify
cd frontend
npm ci
npm run build
```

Há testes de integração com H2 e MockMvc para autenticação, autorização, CRUD, sobreposição de assinaturas, desconto, conflito de reservas e exclusões protegidas. Os testes de JWT cobrem assinatura adulterada, expiração e troca de algoritmo. Consulte os [resultados de validação](docs/VALIDACAO.md).

## Organização

```text
docs/            Requisitos, roteiro, exemplos da API e validação
scripts/         Inicialização em PowerShell
src/test/        Testes do back-end
src/main/java/com/projeto/
  controller/   Endpoints /api e Bean Validation
  service/      Regras de negócio e transações
  repository/   Interfaces JpaRepository e bloqueios
  model/        Entidades JPA
  dto/          Contratos de entrada
  security/     Spring Security, JWT e usuário autenticado
  config/       Inicialização e imagens
frontend/src/
  pages/        Dashboard, login, cadastro e seis páginas de gestão
  components/   Layout, listagem, item, formulário e CRUD reutilizáveis
  services/     Axios com baseURL e interceptores
  contexts/     Sessão e perfis
```

## Regras de negócio

- Reservas devem ocorrer no futuro, entre 08h e 22h, com término após início e precisão de minutos.
- A mesma quadra não recebe reservas sobrepostas. Um bloqueio pessimista na quadra serializa as gravações concorrentes.
- Quadras em manutenção ou indisponíveis não aceitam novas reservas.
- Usuários comuns acessam somente as próprias reservas e assinaturas. A atribuição de perfis é administrativa.
- Planos têm valor positivo, duração de 1 a 366 dias e desconto entre 0 e 100%.
- Assinaturas ativas não se sobrepõem para um cliente; o bloqueio do cliente protege a verificação concorrente.
- O fim é calculado como início + duração − 1 dia, incluindo o primeiro dia. Planos desativados não aceitam contratações ativas.
- Preço, desconto e término são preservados na assinatura quando apenas o status é alterado; trocar plano ou início constitui uma nova contratação.
- O desconto contratado vale nas reservas cuja data está no período da assinatura ativa. O total da reserva é calculado no servidor e arredondado para centavos. Alterar um plano não recalcula reservas já gravadas.
- Não é possível excluir quadras/usuários/planos com vínculos, nem remover o último administrador ou os perfis de sistema.
- Cancelar uma reserva libera o horário e mantém o registro; Excluir remove definitivamente um registro e exige confirmação na interface.

## Autenticação e imagens

O login emite JWT HS256 com validade de 1 hora. O filtro Spring Security valida assinatura, algoritmo, emissor e expiração e consulta os perfis atuais no banco. Senhas usam BCrypt e não são serializadas. O token fica em sessionStorage; sair limpa a sessão no navegador. Sem JWT_SECRET, a chave é aleatória por inicialização e os tokens anteriores deixam de funcionar ao reiniciar. Em Docker, uma chave com pelo menos 32 bytes é obrigatória.

Fotos das quadras aceitam apenas PNG/JPEG até 2 MB, verificam assinatura e decodificação e usam nomes aleatórios. O front oferece preview. As imagens de quadras são públicas; cadastros e reservas exigem login. A imagem de capa foi reaproveitada do projeto original.

O projeto é uma implementação acadêmica local. Não há pagamento real, cobrança recorrente ou provisionamento de infraestrutura em nuvem.

