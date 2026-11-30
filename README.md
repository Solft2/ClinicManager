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
| Matheus de Lima Batista |  |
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

> As funcionalidades abaixo representam o escopo previsto para o sistema. A situação de implementação de cada uma deverá ser confirmada conforme o código-fonte.

### Gerenciamento de pacientes

- Cadastrar pacientes.
- Consultar pacientes.
- Atualizar dados dos pacientes.
- Remover pacientes.

### Gerenciamento de profissionais

- Cadastrar profissionais.
- Consultar profissionais.
- Remover profissionais.
- Diferenciar médicos e enfermeiros por meio de herança.

### Agendamentos e consultas

- Gerenciar agendas dos profissionais.
- Verificar disponibilidade de horários.
- Realizar agendamentos.
- Cancelar consultas.
- Controlar os estados das consultas.

### Planos de saúde

- Gerenciar planos de saúde.
- Consultar informações dos planos.
- Cadastrar e atualizar informações de cobertura.

## 6. Perfis de acesso e permissões

O sistema prevê diferentes perfis de usuários, cada um com responsabilidades específicas.

### Recepcionista

Responsável pelo gerenciamento administrativo da clínica.

**Permissões previstas:**

- Cadastrar, consultar, atualizar e remover pacientes.
- Cadastrar e consultar profissionais, conforme as permissões definidas.
- Consultar agendas e horários disponíveis.
- Realizar agendamentos e cancelamentos.
- Consultar informações dos planos de saúde.
- Cadastrar e atualizar planos e suas coberturas.

### Médico

Responsável pelos atendimentos médicos e registros clínicos.

**Permissões previstas:**

- Consultar sua própria agenda.
- Visualizar informações clínicas dos pacientes relacionados aos seus atendimentos.
- Realizar atendimentos.
- Registrar informações nos prontuários.
- Solicitar e registrar exames.
- Consultar resultados de exames relacionados aos pacientes atendidos.
- Emitir receitas para pacientes atendidos por ele.
- Configurar horários de atendimento e disponibilidade.

### Enfermeiro

Responsável pelas atividades relacionadas à enfermagem.

**Permissões previstas:**

- Consultar sua própria agenda.
- Realizar atendimentos e procedimentos de enfermagem.
- Registrar informações relacionadas aos procedimentos realizados.
- O enfermeiro não poderá emitir receitas médicas.

### Paciente

Responsável por consultar suas próprias informações e utilizar os serviços disponíveis.

**Permissões previstas:**

- Consultar seus dados cadastrais.
- Consultar suas próprias consultas.
- Solicitar cancelamentos.
- Consultar exames, resultados e receitas vinculados ao seu prontuário.
- Consultar informações autorizadas do próprio prontuário.
- Consultar dados do seu plano de saúde.
- Atualizar informações cadastrais permitidas.

### Responsável legal

Poderá possuir uma conta própria no sistema e ser vinculado a um ou mais pacientes menores de idade.

**Permissões previstas:**

- Consultar pacientes vinculados à sua conta.
- Agendar consultas em nome dos pacientes vinculados.
- Solicitar cancelamentos.
- Consultar exames, resultados e receitas conforme as permissões autorizadas.
- Consultar e atualizar dados cadastrais autorizados.

> O acesso deverá respeitar a existência de um vínculo válido e de autorização registrada.

## 7. Estados das consultas

As consultas possuem estados que representam as etapas do atendimento:

| Estado | Descrição |
|---|---|
| **Agendada** | Consulta registrada na agenda. |
| **Confirmada** | Consulta confirmada. |
| **Em andamento** | Atendimento iniciado. |
| **Concluída** | Atendimento finalizado com registro correspondente. |
| **Cancelada** | Consulta cancelada, com liberação do horário. |

As transições entre os estados deverão respeitar as regras de negócio do sistema.

## 8. Regras de negócio

1. **Conflito de horários do médico:** um médico não pode possuir duas consultas no mesmo horário.
2. **Conflito de horários do paciente:** um paciente não pode possuir consultas com horários conflitantes.
3. **Liberação de horário:** quando uma consulta for cancelada, seu horário deverá voltar a ficar disponível na agenda do profissional.
4. **Emissão de receitas:** um médico só poderá emitir receitas para pacientes que tenham sido atendidos por ele.
5. **Vínculo do prontuário:** cada prontuário deverá pertencer a um único paciente.
6. **Conclusão de consulta:** uma consulta não poderá ser finalizada sem possuir um registro de atendimento válido.
7. **Profissional inativo:** um profissional inativo não poderá receber novos agendamentos.
8. **Restrição do enfermeiro:** um enfermeiro não poderá emitir receitas médicas.
9. **Remoção de profissionais:** um profissional não poderá ser removido enquanto possuir consultas futuras agendadas.
10. **Acesso do responsável legal:** um responsável legal só poderá acessar informações e realizar operações em nome de pacientes com os quais possua vínculo válido e autorização registrada.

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

### 10.2. Acesso indevido a informações do paciente

- **Situação:** um usuário tenta acessar dados pessoais ou informações do prontuário sem autorização.
- **Problema:** o sistema não verifica corretamente a autenticação e as permissões do usuário.
- **Impacto:** informações pessoais e clínicas podem ser acessadas indevidamente, comprometendo a privacidade dos pacientes.
- **Mitigação:** implementar autenticação e autorização por perfil, verificando a identidade, as permissões e, quando aplicável, o vínculo com o paciente. Acesso sem autorização deverá ser negado.
- **Classes envolvidas:** `Usuario`, `Paciente`, `Prontuario` e `ResponsavelLegal`.

### 10.3. Desativação de profissional com consultas pendentes

- **Situação:** um profissional é desativado enquanto ainda possui consultas futuras agendadas.
- **Problema:** o sistema altera seu status sem verificar os agendamentos existentes.
- **Impacto:** consultas podem permanecer na agenda de um profissional que não está mais disponível para atendimento.
- **Mitigação:** verificar a existência de consultas futuras e impedir a desativação definitiva até que elas sejam canceladas ou reagendadas para outro profissional disponível, preservando o histórico.
- **Classes envolvidas:** `ProfissionalSaude`, `Medico`, `Agenda` e `Consulta`.

### 10.4. Utilização de plano de saúde vencido

- **Situação:** um recepcionista realiza um agendamento utilizando um plano de saúde vencido ou sem cobertura para o atendimento.
- **Problema:** o sistema confirma o agendamento sem verificar a validade do plano e a cobertura da especialidade ou modalidade.
- **Impacto:** a clínica pode registrar uma consulta como coberta por um plano que não oferece cobertura, causando problemas administrativos e financeiros.
- **Mitigação:** verificar a validade do plano, o status da operadora e a cobertura para a especialidade ou modalidade desejada. Caso a validação falhe, o atendimento não deverá ser confirmado como convênio.
- **Classes envolvidas:** `PlanoSaude`, `Paciente`, `Consulta`, `CoberturaPlano` e `Operadora`.

### 10.5. Alteração da disponibilidade de um profissional com consultas agendadas

- **Situação:** um médico altera ou remove horários de atendimento que já possuem consultas agendadas.
- **Problema:** a disponibilidade é modificada sem verificar os agendamentos associados.
- **Impacto:** consultas podem permanecer registradas em horários nos quais o profissional não estará disponível.
- **Mitigação:** verificar a existência de consultas futuras nos horários afetados e impedir a alteração até que os conflitos sejam resolvidos por cancelamento ou reagendamento. Após isso, atualizar a disponibilidade.
- **Classes envolvidas:** `Agenda`, `Medico`, `HoraAtendimento` e `Consulta`.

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

