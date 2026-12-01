package model;

public class Medico extends ProfissionalSaude {

    private String especialidade;

    public Medico(String nome, String telefone, String email,
                  boolean status, String dataContratacao,
                  String registroDoProfissional, String especialidade) {

        super(nome, telefone, email, status, dataContratacao,
              registroDoProfissional);
        
        validarCampo(especialidade, "Especialidade", false);
        this.especialidade = especialidade;}

    public String getEspecialidade() {
        return especialidade;
    }

    public void setEspecialidade(String especialidade) {
        validarCampo(especialidade, "Especialidade", false);
        this.especialidade = especialidade;}

    @Override
    public void consultarAgenda() {
        System.out.println("Consultando agenda do médico: " + getNome());
    }

    @Override
    public void realizarAtendimento() {
        if (!getStatus()) {
            System.out.println("Médico inativo. Não pode realizar atendimentos.");
            return;
        }

        System.out.println("Médico " + getNome() + " realizando atendimento.");
    }

    @Override
    public boolean validarAtendimento(Consulta consulta) {

        if (consulta == null || !getStatus()) {
            return false;}
        long duracao = consulta.getHorario().calcularDuracao();
        return duracao >= 15;}

    @Override
    public String getAreaAtuacao() {
        return especialidade;}

    @Override
    public String getProcedimentoConvenio() {
        return "CONSULTA_MEDICA";}

}
