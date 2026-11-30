# Roteiro de apresentação

## Preparar

1. Inicie API e React conforme README e confira os dados demonstrativos.
2. Abra http://localhost:5173 e entre com admin / admin123.
3. Use nomes próprios para os registros de demonstração, para conseguir identificá-los ao editar/excluir.

## Demonstrar em cerca de 8 minutos

1. **Tema e base:** mostrar dashboard, quadras e reservas; explicar a organização de jogos e o problema de conflitos de horário.
2. **Arquitetura:** abrir PlanoController, PlanoService, PlanoRepository e Plano. Seguir uma operação da tela até o banco.
3. **Novo modelo Plano:** criar “Plano apresentação”, preço 100, 30 dias e 20%; mostrar na listagem, editar e explicar as validações.
4. **Novo modelo Assinatura:** cadastrar um jogador novo na tela Usuários, associar ao plano e mostrar a data final calculada. Criar assinatura sobreposta e mostrar o erro.
5. **Integração com o tema:** criar uma reserva para o jogador, em período coberto. Para uma quadra de R$120/h, uma hora com desconto de 20% resulta em R$96.
6. **CRUD completo:** editar e excluir a assinatura, depois excluir o plano. Tentar excluir o plano antes da assinatura deve mostrar bloqueio por vínculo.
7. **Autenticação:** sair e entrar como joao / senha123. Mostrar os próprios dados e a ausência dos menus de administração. Explicar que a API também bloqueia acesso indevido.
8. **Extras:** mostrar validação, upload com preview em Quadras e os Dockerfiles. Não declarar deploy realizado sem executar os containers.

## Explicar decisões

- Plano e Assinatura são acréscimos da N2; o vínculo @ManyToOne representa vários contratos para um plano.
- Requests são DTOs validados; Services centralizam negócio e transações; Repositories consultam persistência.
- Desconto e preço são copiados para a assinatura para preservar as condições contratadas.
- Bloqueios no banco impedem que duas requisições simultâneas aprovem o mesmo horário/período após lerem uma lista desatualizada.
- ADMIN administra; USER utiliza o sistema. Cadastro público não concede administração.
- JWT tem validade limitada; senhas usam hash. A API nunca devolve a senha.

## Pendências de entrega do grupo

- Definir o grupo (1 ou 2 alunos) e informar seus nomes ao professor.
- Publicar a versão revisada no repositório GitHub do grupo, mantendo histórico verdadeiro.
- Executar os comandos de validação no computador de apresentação, inclusive o build final com acesso à internet.
- Apresentar até **04/12/2026**, conforme o documento.
