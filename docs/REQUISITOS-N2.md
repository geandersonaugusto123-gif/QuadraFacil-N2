# Correspondência com Avaliacao-N2.pdf

| Item do documento                                        | Implementação / evidência                                                                       |
| -------------------------------------------------------- | ----------------------------------------------------------------------------------------------- |
| Tema livre e base N1                                     | QuadraFácil; preserva domínio de usuário, quadra e agendamento                                  |
| Usuario com nome, username, senha e email                | Entidade Usuario; senha BCrypt, omitida no JSON                                                 |
| Permissao e sua página                                   | Entidade, API /api/permissoes e PermissoesPage                                                  |
| 2 novos modelos                                          | Plano e Assinatura em model/                                                                    |
| @Entity, @Id, @GeneratedValue                            | Presentes nos seis modelos                                                                      |
| Relacionamento entre novos modelos                       | Assinatura.plano: @ManyToOne, N assinaturas para 1 plano                                        |
| JpaRepository para cada entidade                         | PlanoRepository e AssinaturaRepository, além dos quatro modelos de base                         |
| controller → service → repository → model                | Camadas explícitas em pacotes separados                                                         |
| @RestController /api; GET/POST/PUT/DELETE; @PathVariable | PlanoController /api/planos e AssinaturaController /api/assinaturas                             |
| Regra no Service                                         | Validação de duplicidade, plano ativo, período e sobreposição; bloqueio de exclusão com vínculo |
| Spring Security + JWT                                    | SecurityConfig, JwtFilter, JwtService; login /api/auth/login                                    |
| Login e rotas protegidas                                 | LoginPage, AuthContext e ProtectedRoute; autorização também na API                              |
| 2 novas páginas em pages/                                | PlanosPage.tsx e AssinaturasPage.tsx                                                            |
| React Router e menu                                      | Rotas /planos e /assinaturas em App; menu no Layout                                             |
| CRUD no navegador                                        | Formulário de criação/edição, tabela, confirmação e exclusão; acesso de gestão pelo admin       |
| Componentes reutilizáveis                                | RecordList, RecordItem, ControlledForm e CrudPage                                               |
| Formulário controlado useState/useEffect                 | ControlledForm sincroniza estado com registro selecionado                                       |
| Axios services/api.ts baseURL                            | Cliente central, Bearer token e tratamento de sessão expirada                                   |
| @CrossOrigin                                             | Nos controllers; CORS configurado também no Spring Security                                     |
| Editar e Excluir com recarga                             | CrudPage recarrega via GET após cada mutação                                                    |
| React → API → H2/PostgreSQL                              | Integração implementada; H2 padrão e PostgreSQL por ambiente/Compose                            |
| Extra: Bean Validation e erros no formulário             | Requests, ApiExceptionHandler e mensagens por campo                                             |
| Extra: MultipartFile e preview                           | POST /api/quadras/{id}/imagem, UploadService, ControlledForm                                    |
| Extra: Docker back e front                               | Dois Dockerfiles, Nginx e compose.yaml com PostgreSQL                                           |
| GitHub e commits regulares                               | Histórico de commits do repositório da entrega                                                  |
| Apresentar até 04/12/2026                                | Roteiro de demonstração em APRESENTACAO.md                                                      |

## Relações

- Usuario N:N Permissao.
- Usuario 1:N Agendamento; Quadra 1:N Agendamento.
- Usuario 1:N Assinatura; Plano 1:N Assinatura.

Os lados N:1 são mapeados com @ManyToOne. Não há listas bidirecionais serializadas para evitar ciclos JSON. A regra do PDF aceita esse mapeamento; não é necessário colocar @OneToMany no lado oposto.

## Mudanças na base original

| Antes                                 | Agora                                        |
| ------------------------------------- | -------------------------------------------- |
| Servlets manuais e WAR para GlassFish | Controllers REST e JAR com servidor embutido |
| DAOs com JDBC                         | Repositories Spring Data JPA                 |
| Regras dentro das Servlets            | Camada Service transacional                  |
| Páginas HTML/JS separadas             | React + TypeScript, React Router e Axios     |
| Login sem proteção central Spring     | JWT e Spring Security no servidor            |
| PostgreSQL manual por scripts         | H2 persistente ou PostgreSQL configurável    |

O acervo original continua na pasta fornecida pelo usuário. Não há migração automática do banco antigo nem uso das antigas páginas HTML nesta versão.
