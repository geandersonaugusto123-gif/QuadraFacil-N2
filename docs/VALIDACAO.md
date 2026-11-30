# Validação da entrega

## Revisão de 30/11/2026

O comando Maven `test` passou com o `pom.xml` principal em Java 25, mantendo o alvo de compilação Java 17. Foram 16 testes aprovados, sendo 12 de integração e 4 de JWT, sem falhas, erros ou testes ignorados. O empacotamento com `mvn -DskipTests package` também concluiu com sucesso depois dos testes.

O front-end compilou com Node.js 24 e Vite 7 após uma instalação limpa das dependências do lockfile com `npm ci --offline`, usando o cache local. O comando `npm run build` gerou os arquivos em `frontend/dist/`. Docker, PostgreSQL e o fluxo completo no navegador ficam pendentes de verificação.

## Validação de 11/11/2026

## Resultado observado

**16 testes aprovados: 12 testes de integração da API e 4 testes de JWT, sem falhas ou erros.** A execução usou Java 21, Spring Boot 3.5.16, MockMvc e H2 em memória. As 36 classes de aplicação e as duas classes de teste foram compiladas com alvo Java 17.

Os testes exercitam:

- Login correto/incorreto, ausência de token e token falso.
- Bloqueio de administração para jogador e acesso apenas aos próprios registros.
- Cadastro público sem elevação de privilégios e ausência de senha no JSON.
- Criação, consulta, edição e exclusão de Plano e Assinatura.
- Nome de plano duplicado, duração e desconto inválidos e plano desativado.
- Cálculo de término da assinatura e bloqueio de períodos sobrepostos.
- Exclusão de plano vinculado, último administrador e perfil de sistema.
- Aplicação de desconto, conflito de horário e liberação após cancelamento.
- Horários inválidos e quadra em manutenção.
- Upload com conteúdo falso e upload de PNG válido.
- JWT adulterado, expirado, algoritmo trocado e chave fraca.

## Condições da execução

O ambiente desta sessão não conseguiu resolver os servidores de pacotes Maven e npm. Por isso, a execução acima usou um POM de verificação com as versões já disponíveis no computador, preservando o código de aplicação e os testes desta entrega:

| Componente           | Versão usada na verificação |
| -------------------- | --------------------------- |
| Spring Boot          | 3.5.16                      |
| Starter JPA          | 3.5.4                       |
| Spring Data BOM      | 2025.0.2                    |
| Hibernate            | 6.6.22.Final                |
| Spring ORM / Aspects | 6.2.9                       |
| H2                   | 2.4.240                     |
| Compiler plugin      | 3.14.1                      |
| Surefire             | 3.5.6, com forkCount=0      |

O arquivo `pom-validacao-offline.xml` registra essa configuração para reprodução. O `pom.xml` principal mantém as dependências gerenciadas pelo Spring Boot 3.5.16. O build final com esse POM principal ainda precisa ser executado com acesso à internet.

Para reproduzir os testes com o cache de dependências existente neste computador:

```powershell
mvn -f pom-validacao-offline.xml -o -DforkCount=0 test
```

## Verificações pendentes

O front-end foi revisado e formatado, mas **a instalação e o build completos não foram concluídos**: o pacote React Router não estava disponível localmente e o acesso ao npm falhou. A análise TypeScript ficou bloqueada pelos imports desse pacote; os demais arquivos foram analisados com as bibliotecas locais disponíveis. Isso não substitui um build completo nem uma navegação real no navegador.

Docker e integração com PostgreSQL também **não foram executados** nesta sessão. A integração testada da API usou H2. A proteção de concorrência está implementada com bloqueios transacionais, mas não houve teste de carga concorrente.

Antes da apresentação, execute:

```powershell
mvn test
mvn package
cd frontend
npm install
npm run build
npm run dev
```

Depois, percorra o roteiro de `APRESENTACAO.md` no navegador. Para verificar Docker, configure o `.env` e execute `docker compose up --build` na raiz.

