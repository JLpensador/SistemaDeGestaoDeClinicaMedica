# Sistema de Gestão de Clínica Médica — NP2 (Laboratório de POO, 2026.2)

Aplicação Java em console (menu textual) com persistência em **MySQL via JDBC**.
Cadastro de pacientes e médicos (CRUD), agendamento de consultas com regra de
conflito de horário, relatórios e uma demonstração de concorrência.

## Estrutura de pastas
```
ClinicaMedica-NP2/
├── README.md
├── codigo/        projeto Maven (pom.xml, src/main, src/test)
├── banco/         clinica_np2.sql  (criação do banco, tabelas e dados fictícios)
├── relatorio/     relatório técnico em PDF + diagramas
└── video/         vídeo de demonstração (ou arquivo com o link)
```

## Requisitos
- JDK 21 ou superior (`java -version` / `javac -version`)
- Maven 3.9+ (`mvn -v`)
- MySQL 8+ (servidor local ou em Docker) e, opcionalmente, MySQL Workbench
- Driver: `mysql-connector-j` 8.3.0 (baixado pelo Maven)

## Como executar
1. **Banco:** execute `banco/clinica_np2.sql` no MySQL (Workbench: File > Open SQL Script > ⚡;
   ou terminal: `mysql -u root -p < banco/clinica_np2.sql`). Pode ser executado mais de uma vez.
2. **Configuração (sem senha no código):** em `codigo/`, copie `.env.example` para `.env`
   e preencha `DB_URL`, `DB_USER` e `DB_PASS`. O arquivo `.env` não vai para o Git.
3. **Testar a conexão (SELECT 1):**
   ```bash
   cd codigo
   ./executar.sh br.com.clinica.TesteConexao
   ```
4. **Rodar o sistema:**
   ```bash
   ./executar.sh
   ```
   Sem o script, defina as variáveis e use o Maven:
   `DB_PASS=sua_senha mvn compile exec:java`
   (Windows PowerShell: `$env:DB_PASS="sua_senha"; mvn compile exec:java`)

### Testes automatizados
```bash
cd codigo
mvn test
```
Os testes de modelo rodam sem banco. Os testes de integração (casos T01–T11) usam o MySQL
configurado no `.env`/variáveis de ambiente; se o banco estiver fora do ar, são ignorados.
Eles apagam apenas os registros que criaram.

### Gerar o JAR executável
```bash
mvn package
DB_PASS=sua_senha java -jar target/ClinicaMediccaNP2-1.0-SNAPSHOT.jar
```

## Organização do código (`codigo/src/main/java/br/com/clinica`)
| Pacote | Responsabilidade |
|---|---|
| `modelo` | `Pessoa` (abstrata), `Paciente`, `Medico`, `Consulta`, `StatusConsulta`: atributos privados e validações |
| `persistencia` | `ConexaoBanco` e repositórios JDBC (`PreparedStatement`, `try-with-resources`) |
| `servico` | `ClinicaServico`: regras (agenda, existência de paciente/médico) e tradução de erros do banco |
| `ui` | `MenuPrincipal` e `Console`: menu e leitura validada do teclado |
| `relatorio` | `RelatorioEmSegundoPlano`: demonstração com `ExecutorService` |

## Decisões principais
- **Conflito de horário:** o banco tem a coluna gerada `horario_ativo` (só preenchida quando o
  status é AGENDADA) e o índice `UNIQUE (medico_id, horario_ativo)`. Assim o MySQL garante que um
  médico não tenha duas consultas ativas no mesmo horário, mesmo com acessos simultâneos, e
  cancelar/realizar libera o horário. O serviço faz uma verificação prévia só para dar mensagem amigável.
- **Exclusão com vínculo:** paciente ou médico com consultas **não pode ser excluído**
  (`ON DELETE RESTRICT`); o sistema mostra uma mensagem explicativa.
- **Herança:** `Pessoa` é abstrata porque `Paciente` e `Medico` compartilham `id`, `nome` e a validação do nome.
- **Coleções:** `List/ArrayList` guardam em memória o resultado das buscas JDBC; a persistência real está no MySQL.

## Equipe
João Luiz Borges Morais, 20251112482, Engenharia de Software
Samuel Araújo Monteiro Filho - 20251112133
Joel Costa Silva - 20251113088
