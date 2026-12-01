package model;

public class Enfermeiro extends ProfissionalSaude {

    private String setor;

    public Enfermeiro(String nome, String telefone, String email,
                      boolean status, String dataContratacao,
                      String registroDoProfissional, String setor) {

        super(nome, telefone, email, status, dataContratacao,
              registroDoProfissional);

        validarCampo(setor, "Setor", false);
        this.setor = setor;}

    public String getSetor() {
        return setor;
    }
    public void setSetor(String setor) {
        validarCampo(setor, "Setor", false);
        this.setor = setor;}

    @Override
    public void consultarAgenda() {
        System.out.println("Consultando agenda do enfermeiro: " + getNome());
    }

    @Override
    public void realizarAtendimento() {
        if (!getStatus()) {
            System.out.println("Enfermeiro inativo. Não pode realizar atendimentos.");
            return;
        }

        System.out.println("Enfermeiro " + getNome() + " realizando atendimento.");
    }
   
    @Override
    public boolean validarAtendimento(Consulta consulta) {
        if (consulta == null || !getStatus()) {
            return false;}
        long duracao = consulta.getHorario().calcularDuracao();
        return duracao > 0 && duracao <= 30;}

    @Override
    public String getAreaAtuacao() {
        return setor;}
    
    @Override
    public String getProcedimentoConvenio() {
        return "CONSULTA_ENFERMAGEM";}
}
