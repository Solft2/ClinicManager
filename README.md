# ClinicManager

> Sistema em Java para simular o gerenciamento de uma clínica médica.

---

## Índice

- [1. Descrição do projeto](#1-descrição-do-projeto)
- [2. Integrantes](#2-integrantes)
- [3. Tecnologias utilizadas](#3-tecnologias-utilizadas)
- [4. Persistência](#4-persistência)
- [5. Funcionalidades do sistema](#5-funcionalidades-do-sistema)
- [6. Perfis de acesso e permissões](#6-perfis-de-acesso-e-permissões)
- [7. Estados das consultas](#7-estados-das-consultas)
- [8. Regras de negócio](#8-regras-de-negócio)
- [9. Diagrama UML](#9-diagrama-uml)
- [10. Situações de impacto e risco](#10-situações-de-impacto-e-risco)
- [11. Instruções para execução](#11-instruções-para-execução)
- [12. Repositório](#12-repositório)
- [13. Observações e limitações](#13-observações-e-limitações)

---

## 1. Descrição do projeto

O **ClinicManager** é um sistema desenvolvido em Java para simular o gerenciamento de uma clínica médica.

O sistema tem como objetivo organizar as atividades administrativas e clínicas, permitindo o gerenciamento de pacientes, profissionais da saúde, consultas, agendamentos, prontuários e planos de saúde.

A aplicação utiliza conceitos de Programação Orientada a Objetos (POO), como herança, encapsulamento, abstração e polimorfismo.

## 2. Integrantes

| Nome | Matrícula |
|---|---|
| Amaro Sales de Souza Neto | 20240016094 |
| Arthur Eric Torres Galvão | 20250055514 |
| Ketlin Nascimento dos Anjos | 20230065086 |
| Matheus de Lima Batista | 20250062340 |
| Sara Torquato Reyes | 20240013459 |

## 3. Tecnologias utilizadas

| Área | Tecnologia |
|---|---|
| Linguagem | Java 26 |
| Persistência | Arquivos `.txt` |
| IDE | Visual Studio Code |
| Controle de versão | Git e GitHub |

## 4. Persistência

O sistema armazena pacientes, profissionais, agendas e consultas em arquivos `.txt` na pasta `dados`. Os dados desses arquivos são carregados quando o programa inicia e gravados durante as operações correspondentes.

As classes de plano de saúde, operadora e cobertura não possuem repositórios ou persistência em arquivo. Essas informações existem apenas enquanto forem mantidas em memória.

## 5. Funcionalidades do sistema

O menu atual permite:

### Pacientes

- Cadastrar, listar, buscar, atualizar e remover pacientes.

### Profissionais

- Cadastrar, listar, buscar, atualizar e remover médicos e enfermeiros.

### Agendas

- Cadastrar e listar horários.
- Consultar disponibilidade.
- Ocupar e liberar horários.

### Consultas

- Agendar, listar e buscar consultas.
- Cancelar consultas.
- Atualizar o status para `REALIZADA` ou `CANCELADA`.

### Planos de saúde — operações disponíveis nas classes do modelo

As operações abaixo existem nas classes, mas não estão disponíveis pelo menu e não são persistidas:

- Associar um plano válido a um paciente e remover essa associação. (`Paciente`)
- Verificar a validade do plano e o status da operadora. (`PlanoSaude`, `Operadora`)
- Ativar ou desativar um plano. (`PlanoSaude`)
- Adicionar coberturas e consultar se há cobertura para um tipo de atendimento, especialidade e procedimento. (`PlanoSaude`)
- Verificar, atualizar, ativar ou desativar uma cobertura. (`CoberturaPlano`)
- Atualizar os dados de contato de uma operadora e ativá-la ou desativá-la. (`Operadora`)


## 6. Perfis de acesso e permissões

| Perfil | Permissões |
|---|---|
| Administrador | Cadastrar recepcionistas e gerenciar usuários. |
| Recepcionista | Cadastrar, consultar, atualizar e remover pacientes; consultar e gerenciar profissionais; consultar agendas; realizar agendamentos e cancelamentos; consultar e gerenciar planos e coberturas. |
| Médico | **Previsto:** consultar a própria agenda, realizar atendimentos e acessar registros clínicos, exames e receitas de seus pacientes. |
| Enfermeiro | **Previsto:** consultar a própria agenda, realizar atendimentos de enfermagem e registrar procedimentos. |
| Paciente | **Previsto:** consultar e atualizar dados próprios, consultas, prontuário e informações do plano. |
| Responsável legal | **Previsto:** acessar informações e realizar operações para pacientes vinculados, mediante autorização. |

## 7. Estados das consultas

A enumeração `StatusConsultas` define três estados:

| Estado | Descrição |
|---|---|
| `AGENDADA` | Consulta marcada e horário reservado. |
| `REALIZADA` | Consulta marcada como realizada no sistema. |
| `CANCELADA` | Consulta cancelada e horário liberado. |

As transições permitidas pelo sistema são:

- `AGENDADA` → `REALIZADA`
- `AGENDADA` → `CANCELADA`


## 8. Regras de negócio

### Regras implementadas

1. Um paciente não pode ser cadastrado com prontuário já existente. (`PacienteRepository`)
2. Um paciente só pode ser atualizado se estiver cadastrado. (`PacienteRepository`)
3. Um paciente só pode ser removido se estiver cadastrado. (`PacienteRepository`)
4. Um profissional não pode ser cadastrado com registro já existente. (`ProfissionalSaudeRepository`)
5. Um profissional só pode ser atualizado se estiver cadastrado. (`ProfissionalSaudeRepository`)
6. A atualização não pode atribuir a um profissional o registro de outro já cadastrado. (`ProfissionalSaudeRepository`)
7. Pelo menu, a atualização mantém o tipo do profissional — médico ou enfermeiro. (`Main`, `ProfissionalSaudeRepository`)
8. Um profissional só pode ser removido se estiver cadastrado. (`ProfissionalSaudeRepository`)
9. Uma agenda precisa ter um profissional responsável. (`Agenda`)
10. Não é possível adicionar um horário nulo à agenda. (`Agenda`)
11. A agenda recusa horários que conflitam com outro horário cadastrado. (`Agenda`, `HoraAtendimento`)
12. Um profissional inativo não tem horários considerados disponíveis. (`Agenda`)
13. A data de um horário não pode ser nula. (`HoraAtendimento`)
14. Os horários de início e fim não podem ser nulos. (`HoraAtendimento`)
15. O horário de início deve ser anterior ao horário de fim. (`HoraAtendimento`)
16. O identificador da consulta não pode ser vazio. (`Consulta`)
17. Uma consulta precisa de paciente, profissional, horário, tipo e status. (`Consulta`)
18. O repositório de consultas recusa IDs duplicados, referências ou horários inexistentes e uma consulta `AGENDADA` para um horário já ocupado por outra consulta do mesmo profissional. (`ConsultaRepository`)

### Polimorfismo no código

- `ProfissionalSaude` define os métodos abstratos `consultarAgenda()` e `realizarAtendimento()`. `Medico` e `Enfermeiro` implementam esses métodos.
- `Main` usa uma variável do tipo `ProfissionalSaude` que pode referenciar um `Medico` ou um `Enfermeiro`.
- `ProfissionalSaudeRepository` mantém os dois subtipos em uma coleção de `ProfissionalSaude`. O repositório identifica o subtipo ao carregar e salvar os dados.


## 9. Diagrama UML

O diagrama UML apresenta a estrutura das classes do sistema e seus relacionamentos, incluindo herança, atributos, métodos e associações.

**[Visualizar diagrama UML]([https://mermaid.live/edit#pako:eNq1WNtu2zgQ_RWBT3YrCbHjXGwEAQw7uxsgzRZpsA-FXybS2OGuxBFIykibJv_Sb-mPLXSzRIlyHCw2TxTncO63-JkFFCKbsZVciSACpZYcNhLi7NtxHCe_cz6jUgTOc3Wb_V1cwIPSEgJ9edm8975oycXGERSj7V5jhGsSVhrGwKMm4SPoFCL-HeQSQlKDjKm7Y-EWD4bVi5fs0NIcAo5Co6l7JS-RJHQKkpONGoKGW1ABj1FoKwJFiBIDk_Y5AkFfIA3RSXZHw6iElEp5jRsMnQeiCEGYtitFAQfZANYMhwZUYkxbbCKHe9xYOWXg-_5e50lac6U4CYgKgw7LgNIYR2nQqepz7YKElqAhAKtvJW640pKW1FTDsCogodJIg5xvUIQwGH5oOaWwea5RhEUQGxCLvZ8w5AHZUwVVggGHiIfQimZHi7eV2KPDlVijjJHLHj0UapL_o_yCSUt2NxEkqoSEgi0aIfFuuNKvf5CEhrxX55EkmPkY8iDjJjOo5DQQtKXybC-GLUq-5gHIJc8k8wdehGKQpZLrcJExdJ01j-3vI670TpwqmWyRq8HQsSptvKYgTWplDxb5gPI9ryzhaGnVissNBRAtQWNeUF3SPY8xd_51LnUP4DceW0s4rBwV2aOxILGOuKYBpVr2hM503kG-OsQ1izLv7XXCQzODqzmQlIc38jvp6TleOyCPhcYG5p4n1MRonrRbXNYYKwOUpVF-VKgL1KAg7u3T9cQxffFnghJCkuBQdeob1TkPKzGNUdICpEYuuXiEPRn4l6U_7lIJNN9St1ks6AGlTiXkGrw6QfWt7BlXyegbmlVn2fEd7DianTFElakEsjMrzUuLw2u_Pr9n9QlE8ve-lSibiNDaNJreg8NXo5LVfsv63GAttmaU2uPhrY3HWhGN73cN3MbyFqCNQW_CNdtWlRyZJq4pzDVY96RZ7rKaTY9PLQCLc9veaW1ZmJcgaE6iXrQsbNpd5RA22d_896vb5Xw5b97dXc1vrr-2Lhfz28XVTePSosQdbiTc4oYCTldPASaZvI4qFWGvPXlaXYttFpb_zKts-3eYkOKa5Lc3Vt0-YLEf9VEr55v0ClP-G3Xxw_N2CllpbWV2oM6cyvHF3voGqF4sDZU64BUbrZjjeZflqVwIZ9XK9-tnYxkoiQWSPM9ZsSPf_7BincVllk3KXz-z5at6vBvgu0e11LZ79mL73LXvUUu_zpMMeW_vUgamVXSGb6udoyX-yPdztTutsh4rzSCUb7vwRtu1BMDs2LXuRh_vsdKQ0K1Az_txaS90m_l1LTi-f9lN_P7KK_B90W1XYo4uLtuRaoGqa-ayjeQhm2mZostilDFkn-w5e75i-hFjXLGZs2ISw_TJC0H-4wUUkVyxlXhhLktAfCWKKxaS0s0jm60hUuiyNAlBY_mLyg6S_2iwoFRoNhudH-c82OyZPbHZaOqfnp-OJ9Px2fHZ6GRyduKyb2zmjY4m_ujkfDQ9H48np9Ojs_MXl33P5Y78yfRsMj4ZjY_Hk5Oj6fH45V_s18oh](https://mermaid.live/edit#pako:eNq9Wd1v2zYQ_1cEYQ92ahl1nDSLUQQwbHfLkLqBm_Wh8x4uEu2wk0iBpIy0afK3D9QHJVKk5HbA8qSQP973He_oJz-kEfJnfhgD50sMewbJlm2J53levubdIs4peE_Vqvx7-xbuuWAQiqur5nrwUTBM9h6hCbKtCxSjHSXWPZQAjpsbr_ZIrGmCBkOvgJibdyU1J2AlSdp3QWQQ42_AlhBRPpACj5R4o0KYoXegOKqOPcsPwzQQYkQE0o1TKZQySkQGDFPbbgQC1sBDnCAirAhEIsRQqO_dxkDoR8gi5KXq09T7VnF2mmapsXdbsJTBCajlGQy9W7tEKeU8wxryntIYAdFdwjkNMbAGsFZR90WOZyihB8Q0ui2Q7ufKYYPxeNzvXUZ3mHNMCcSFxY_LgVI3jwsQGXf5fkGJYCAgBKvzGdpjLhhd0qYYpvU_5iwc9iy93GDk9OLGys2VOfgAzGbrCHH3ZkgJz2IBbL5HJILB8MRwZuGmuUAkqoLypMM771GEQ2rPPMRTFGKIcQTt5Fg1N-0qchOlETxGOVu0WhTsC8EV2SGWIMwcinIkKGsFhVx0Klbs5gf_R0UKcoYS7QRjiKeUcDggLdSDG8zFy--UQYPpi_dAGZjKS9Bg6FkPtKNecZPFy5RGj_oIh3KLSaKysBJ6oOW3Pf0OiOEdDoEtsWSD73EZTDL7Rx4mkuDI2-HEfj7GXCh2vCRyQJgfpR4Ns7QW9miW94j9yCmLpw2pDJff0BDiJQiU18D21h1OUO7X65xrB-AdTqxVN6oMFduKobRdJYItdAq2FUoys6He4cQJwbWr4kFPZCwo2cVY0AHNBHOEke7Io_x2jJsWZaLb64qe8oHqc9LyoyeNU8eVFZjB8VBIrGHucEqbGIFT84aUl16lALfcs9JP15G7Z6m6gKHq4CwdVPMa7K4NZVQUpjdUbPWsOJUoQ0nnvW7o2irmBa6wQG8RNi1rtDOIZAliIDAlekdzO9_cXS_-vJlvmquLD-tPq_X1hw6GpqeOZTj_bbVezpfz5tpmNb-5_mwsLubrxeqmsWgR4kOKGESUOULdNaqEJP3SNcLItgqMxr2qQXkX9EOjzIKkX3rnnJKlHYf5XHJ19dZd405J19o9_2ivZ-uj65FF90DtGVp9uTyU07BuyhCiC2ACYYbJA3RcN58sHaHmM9puOhb0HjGRMcglePHC6v9WwVHaDIZ1zNmCIKfkdPbaVKhzhPtU97H2e60IC-oeEZSCqq8wVLZfXQ3G9nj7qSFBdVlKhoEyeFe3WsPlbTHSB4CRvI9CVFa94y7HpgXMrrVvArfeYI5i3zuxNB4TlArHxe-x03l5KentfM_9dMQMVVyiSuauokX7-6Sfd69e_mpKhB5gpdORLf2tRstREGsqXQHuQnU8JG1QSjkWlH3Vg-5VCBHIxwY2qFqwrqHhjsoiX6ZzRVtP5PuMh8BuKWu8FdUPVo7GSJmxAS3MxvN7xS5T-U6jke_PwVbLdYxtGmeOt4_JyGGo6o1kUD3N9I6MylrViZFXrUW021Y1j35LFbN1h3kYQ3vDOjV66L2H9KXIzVFJS7cAh1iWa8i3-rvMqt1zClTSq4q33RC1U7txyqHN-6s44PDjdTTA0VCJ6XAZjvoDOwQSojgHd3vTsm8x3AbtGazRnoaYrh5DlMrGuNUzVxt1x-xqua7JQZa2_0prkxGBE-Sk8gccoJPAe8DGoVcJYDIAtuez8lb46-_hL1YS5a8Pb78HQasmaXuuVGxPpzm-eD7sAdXPb02Ryresrf96PJ5sfS8IrrytL7_aZGa2Jy1FQJ6hQVCQOtn6rceTWTUh86YAanZX5xoiGDbqxLps1nXIMd-qIxLp6B40jGWyVd6onhsM9qW9231MPUgUMir4iRXe6OAsPtCbv1p2rSV0aFmh7akcBN-vWumkCdVO2eKMjZzNYo2aOx5facHgDHXzzNGJZBzsySgD3ZVafRLV-53nisVOiCWYzWB1mLQtg-tAv_SOk6bEPXDzQnPAOvIuL9TdStaQfrUU1qWIArRFdYrUL0gLoQemWtYj0CJwa9lR-lpqtDYc9VDtGz7xR_6e4cifCZahkZ8gloD813-S57a-eEAJ2vozb-szFGWPQQTsnyCkMWVbf0ue_ZGfAvlMaVKRYDTbP_izHcQcjfwsjUCg8sd-Bcl_bl7QjAh_dn45yWn4syf_0Z8FFxfj87Oz8_Oz018vLs6m08nI_yqXJ-OLyenZm4vpdHp5fv76zfPI_5azPR1PLienl5dvppOz6fRicvn8LznalTU))**

<!-- Adicione aqui o link ou o caminho do arquivo do diagrama. -->

## 10. Situações de impacto e risco

### 10.1. Reserva simultânea do mesmo horário

- **Situação:** duas instâncias do sistema tentam agendar o mesmo horário para um profissional.
- **Problema:** cada instância mantém consultas e agendas em memória e não há bloqueio compartilhado entre processos. As duas podem verificar o horário antes de qualquer uma salvar a reserva.
- **Impacto:** os arquivos podem ficar inconsistentes ou uma gravação pode sobrescrever dados da outra instância.
- **Mitigação:** proteger a verificação e a reserva com um mecanismo de sincronização entre instâncias, por exemplo, um bloqueio de arquivo ou banco de dados com transação.
- **Classes envolvidas:** `ConsultaRepository`, `AgendaRepository`, `Agenda` e `HoraAtendimento`.

### 10.2. Acesso ao sistema sem autenticação

- **Situação:** uma pessoa executa o programa e acessa os menus.
- **Problema:** o código atual não implementa login, autenticação ou permissões por usuário; também não encontrei `usuarios.txt`.
- **Impacto:** qualquer pessoa com acesso ao programa pode usar as operações disponíveis e consultar ou alterar os dados armazenados.
- **Mitigação:** implementar autenticação e autorização, limitando as operações conforme o perfil do usuário.
- **Classes envolvidas:** `Main` e as classes de repositório.

### 10.3. Desativação ou remoção de profissional com consultas futuras

- **Situação:** um profissional com consultas `AGENDADA` é desativado ou removido.
- **Problema:** `ProfissionalSaudeRepository` altera o status ou remove o profissional sem verificar as consultas vinculadas.
- **Impacto:** consultas podem permanecer associadas a um profissional inativo. Se ele for removido, o carregamento posterior das consultas pode falhar porque o profissional não será encontrado.
- **Mitigação:** verificar as consultas agendadas antes de desativar ou remover o profissional e exigir que sejam canceladas ou transferidas antes de concluir a operação.
- **Classes envolvidas:** `ProfissionalSaudeRepository`, `ProfissionalSaude`, `ConsultaRepository` e `Agenda`.

### 10.4. Campos contendo ponto e vírgula

- **Situação:** um dado cadastrado contém `;`, que também é usado como separador nos arquivos `.txt`.
- **Problema:** os repositórios dividem os registros por esse caractere sem escapar seu uso dentro dos valores. Alguns carregadores rejeitam a linha; outros podem ignorá-la.
- **Impacto:** dados podem ser carregados incorretamente ou deixar de aparecer após reiniciar o sistema.
- **Mitigação:** escapar ou validar o separador nos campos, ou adotar um formato que trate corretamente delimitadores dentro dos valores.
- **Classes envolvidas:** `PacienteRepository`, `ProfissionalSaudeRepository`, `AgendaRepository` e `ConsultaRepository`.

### 10.5. Liberação manual de horário com consulta agendada

- **Situação:** alguém libera pelo menu de agendas um horário que possui uma consulta `AGENDADA`.
- **Problema:** `Main` libera o horário sem consultar o `ConsultaRepository`. A consulta continua agendada, embora o horário passe a constar como disponível.
- **Impacto:** os dados da agenda e da consulta ficam inconsistentes. Ao iniciar o sistema novamente, o carregamento pode falhar porque uma consulta `AGENDADA` está associada a um horário disponível.
- **Mitigação:** impedir a liberação manual de horários associados a consultas agendadas. Para liberar esse horário, cancelar a consulta pelo fluxo de `ConsultaRepository.cancelar()`.
- **Classes envolvidas:** `Main`, `Agenda`, `HoraAtendimento` e `ConsultaRepository`.


## 11. Instruções para execução

### Pré-requisitos

- Java (JDK) instalado.

### Como executar

1. Clone o repositório:

   ```bash
   git clone https://github.com/Solft2/ClinicManager.git
   ```

2. Acesse a pasta do projeto:

   ```bash
   cd ClinicManager
   ```

3. Compile:

   ```bash
   javac -encoding UTF-8 -d bin $(find src -name "*.java")
   ```

4. Execute a partir da pasta do projeto (onde fica a pasta `dados`):

   ```bash
   java -cp bin Main
   ```

### Primeiro acesso

Se não existir nenhum usuário, o sistema cria um administrador:

- **Login:** `admin`
- **Senha:** `admin123`

O administrador pode cadastrar recepcionistas em **5 - Gerenciar usuários**. A recepcionista não pode cadastrar, atualizar ou remover profissionais, nem gerenciar usuários. Depois de 3 senhas erradas, a conta é bloqueada e só um administrador desbloqueia.

## 12. Repositório

[GitHub: Solft2/ClinicManager](https://github.com/Solft2/ClinicManager)

## 13. Observações e limitações

- A cobertura dos planos de saúde é mantida localmente pelo sistema.
- Não existe integração automática com as operadoras de planos de saúde nesta versão.

