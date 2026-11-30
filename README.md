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
| Sara Torquato Reyes |  |

## 3. Tecnologias utilizadas

| Área | Tecnologia |
|---|---|
| Linguagem | Java 26 |
| Persistência | Arquivos `.txt` |
| IDE | Visual Studio Code |
| Controle de versão | Git e GitHub |

## 4. Persistência

Os dados do sistema são armazenados em arquivos `.txt` na própria aplicação.

A persistência permite manter as informações cadastradas mesmo após o encerramento do programa, possibilitando sua recuperação em execuções posteriores.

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

### Planos de saúde 

- Associar um plano válido a um paciente e remover essa associação. (`Paciente`)
- Verificar se um plano está ativo, dentro da validade e vinculado a uma operadora ativa. (`PlanoSaude`)
- Ativar ou desativar um plano. (`PlanoSaude`)
- Adicionar coberturas a um plano e consultar se ele cobre um tipo de atendimento, especialidade e procedimento. (`PlanoSaude`)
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
| `REALIZADA` | Consulta marcada como realizada. |
| `CANCELADA` | Consulta cancelada e horário liberado. |

As transições implementadas são:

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
7. A atualização deve manter o tipo do profissional: médico ou enfermeiro. (`ProfissionalSaudeRepository`)
8. Um profissional só pode ser removido se estiver cadastrado. (`ProfissionalSaudeRepository`)
9. Uma agenda precisa ter um profissional responsável. (`Agenda`)
10. Não é possível adicionar um horário nulo à agenda. (`Agenda`)
11. A agenda recusa horários que conflitam com outro horário cadastrado. (`Agenda`, `HoraAtendimento`)
12. Um profissional inativo não tem horários considerados disponíveis. (`Agenda`)
13. A data de um horário não pode ser nula. (`HoraAtendimento`)
14. Os horários de início e fim não podem ser nulos. (`HoraAtendimento`)
15. O início do horário deve ser anterior ao fim. (`HoraAtendimento`)
16. O identificador da consulta não pode ser vazio. (`Consulta`)
17. Uma consulta precisa de paciente, profissional, horário, tipo e status. (`Consulta`)
18. O cadastro de consulta verifica se o identificador não está repetido, se as referências e o horário existem e se já há uma consulta agendada para o mesmo profissional e horário. (`ConsultaRepository`)

### Polimorfismo

- `ProfissionalSaude` declara `consultarAgenda()` e `realizarAtendimento()` como métodos abstratos. `Medico` e `Enfermeiro` fornecem implementações próprias.
- O repositório mantém médicos e enfermeiros em uma coleção de `ProfissionalSaude`, usando o tipo específico de cada objeto ao salvar e carregar os dados.
- O menu cria um `Medico` ou `Enfermeiro` conforme o tipo selecionado, mas trabalha com a variável comum `ProfissionalSaude`.

## 9. Diagrama UML

O diagrama UML apresenta a estrutura das classes do sistema e seus relacionamentos, incluindo herança, atributos, métodos e associações.

**[Visualizar diagrama UML](https://mermaid.live/edit#pako:eNq1WNtu2zgQ_RWBT3YrCbHjXGwEAQw7uxsgzRZpsA-FXybS2OGuxBFIykibJv_Sb-mPLXSzRIlyHCw2TxTncO63-JkFFCKbsZVciSACpZYcNhLi7NtxHCe_cz6jUgTOc3Wb_V1cwIPSEgJ9edm8975oycXGERSj7V5jhGsSVhrGwKMm4SPoFCL-HeQSQlKDjKm7Y-EWD4bVi5fs0NIcAo5Co6l7JS-RJHQKkpONGoKGW1ABj1FoKwJFiBIDk_Y5AkFfIA3RSXZHw6iElEp5jRsMnQeiCEGYtitFAQfZANYMhwZUYkxbbCKHe9xYOWXg-_5e50lac6U4CYgKgw7LgNIYR2nQqepz7YKElqAhAKtvJW640pKW1FTDsCogodJIg5xvUIQwGH5oOaWwea5RhEUQGxCLvZ8w5AHZUwVVggGHiIfQimZHi7eV2KPDlVijjJHLHj0UapL_o_yCSUt2NxEkqoSEgi0aIfFuuNKvf5CEhrxX55EkmPkY8iDjJjOo5DQQtKXybC-GLUq-5gHIJc8k8wdehGKQpZLrcJExdJ01j-3vI670TpwqmWyRq8HQsSptvKYgTWplDxb5gPI9ryzhaGnVissNBRAtQWNeUF3SPY8xd_51LnUP4DceW0s4rBwV2aOxILGOuKYBpVr2hM503kG-OsQ1izLv7XXCQzODqzmQlIc38jvp6TleOyCPhcYG5p4n1MRonrRbXNYYKwOUpVF-VKgL1KAg7u3T9cQxffFnghJCkuBQdeob1TkPKzGNUdICpEYuuXiEPRn4l6U_7lIJNN9St1ks6AGlTiXkGrw6QfWt7BlXyegbmlVn2fEd7DianTFElakEsjMrzUuLw2u_Pr9n9QlE8ve-lSibiNDaNJreg8NXo5LVfsv63GAttmaU2uPhrY3HWhGN73cN3MbyFqCNQW_CNdtWlRyZJq4pzDVY96RZ7rKaTY9PLQCLc9veaW1ZmJcgaE6iXrQsbNpd5RA22d_896vb5Xw5b97dXc1vrr-2Lhfz28XVTePSosQdbiTc4oYCTldPASaZvI4qFWGvPXlaXYttFpb_zKts-3eYkOKa5Lc3Vt0-YLEf9VEr55v0ClP-G3Xxw_N2CllpbWV2oM6cyvHF3voGqF4sDZU64BUbrZjjeZflqVwIZ9XK9-tnYxkoiQWSPM9ZsSPf_7BincVllk3KXz-z5at6vBvgu0e11LZ79mL73LXvUUu_zpMMeW_vUgamVXSGb6udoyX-yPdztTutsh4rzSCUb7vwRtu1BMDs2LXuRh_vsdKQ0K1Az_txaS90m_l1LTi-f9lN_P7KK_B90W1XYo4uLtuRaoGqa-ayjeQhm2mZostilDFkn-w5e75i-hFjXLGZs2ISw_TJC0H-4wUUkVyxlXhhLktAfCWKKxaS0s0jm60hUuiyNAlBY_mLyg6S_2iwoFRoNhudH-c82OyZPbHZaOqfnp-OJ9Px2fHZ6GRyduKyb2zmjY4m_ujkfDQ9H48np9Ojs_MXl33P5Y78yfRsMj4ZjY_Hk5Oj6fH45V_s18oh)**

<!-- Adicione aqui o link ou o caminho do arquivo do diagrama. -->

## 10. Situações de impacto e risco

### 10.1. Conflito entre agendamentos simultâneos

- **Situação:** dois recepcionistas tentam realizar um agendamento para o mesmo médico e horário.
- **Problema:** ambos verificam a disponibilidade antes que a primeira operação registre a reserva.
- **Impacto:** duas consultas podem ser registradas para o mesmo profissional e horário, causando conflitos na agenda.
- **Mitigação:** implementar controle de concorrência, garantindo que a verificação e a reserva do horário ocorram de forma atômica. A segunda tentativa deverá ser recusada e informar que o horário não está mais disponível.
- **Classes envolvidas:** `Agenda`, `HoraAtendimento` e `Consulta`.

### 10.2. Senhas em texto puro

- **Situação:** o README anexado menciona senhas armazenadas em `usuarios.txt`.
- **Problema:** não encontrei `usuarios.txt` nem código de autenticação no projeto disponível; portanto, não foi possível confirmar como as senhas são armazenadas.
- **Impacto:** se forem armazenadas sem proteção, alguém com acesso ao arquivo poderá lê-las.
- **Mitigação:** antes de documentar esse risco como comportamento atual, confirmar a implementação de usuários e senhas no código.


### 10.3. Desativação de profissional com consultas pendentes

- **Situação:** um profissional é desativado enquanto ainda possui consultas futuras agendadas.
- **Problema:** o sistema altera seu status sem verificar os agendamentos existentes.
- **Impacto:** consultas podem permanecer na agenda de um profissional que não está mais disponível para atendimento.
- **Mitigação:** verificar a existência de consultas futuras e impedir a desativação definitiva até que elas sejam canceladas ou reagendadas para outro profissional disponível, preservando o histórico.
- **Classes envolvidas:** `ProfissionalSaude`, `Medico`, `Agenda` e `Consulta`.

### 10.4. Campos contendo ponto e vírgula

- **Situação:** um dado cadastrado contém `;`, que também é usado como separador dos arquivos `.txt`.
- **Problema:** os repositórios dividem os registros pelo ponto e vírgula e não escapam esse caractere nos valores.
- **Impacto:** o registro pode ser interpretado com campos incorretos ou rejeitado ao carregar os dados.
- **Mitigação:** escapar o separador, validar e rejeitar `;` nos campos ou usar um formato com suporte a delimitadores, como CSV corretamente tratado.
- **Classes envolvidas:** `PacienteRepository`, `ProfissionalSaudeRepository`, `AgendaRepository` e `ConsultaRepository`.


### 10.5. Liberação manual de horário reservado

- **Situação:** um horário com consulta agendada é liberado pelo menu de agendas.
- **Problema:** a operação de liberar horário não verifica se há uma consulta `AGENDADA` vinculada àquele horário.
- **Impacto:** o horário pode voltar a aparecer como disponível, permitindo uma nova reserva enquanto a consulta original continua registrada.
- **Mitigação:** verificar as consultas vinculadas antes de liberar o horário e impedir a operação enquanto houver consulta agendada.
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

