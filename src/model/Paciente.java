package model;

import exceptions.PlanoInvalidoException;

public class Paciente extends Pessoa {

    private String prontuario;
    private String dataNascimento;
    private String endereco;
    private PlanoSaude planoSaude;

    public Paciente(String nome, String telefone, String email,
                    String prontuario, String dataNascimento, String endereco) {

        super(nome, telefone, email);
        validarCampo(prontuario, "Prontuário", true);
        validarCampo(dataNascimento, "Data de nascimento", false);
        validarCampo(endereco, "Endereço", false);

        this.prontuario = prontuario;
        this.dataNascimento = dataNascimento;
        this.endereco = endereco;
        this.planoSaude = null;
    }

    public String getProntuario() {
        return prontuario;
    }

    public String getDataNascimento() {
        return dataNascimento;
    }

    public String getEndereco() {
        return endereco;
    }
    
   public PlanoSaude getPlanoSaude() {
        return planoSaude;}

    public boolean possuiPlanoSaude() {
        return planoSaude != null;}

    public void associarPlanoSaude(PlanoSaude planoSaude) {

        if (planoSaude == null) {
            throw new PlanoInvalidoException(
                "O plano de saúde não pode ser nulo");}
// DPS VERIFICAR PRA COLOCAR UMA CATEGORIA DE SEM PLANO? pro sistema fica mais fácil criar tipo um plano pra ser sem plano
        //tipo, particular ou sla, mas foi a solução q foi mais fácil agora

        if (!planoSaude.verificarValidade()) {
            throw new PlanoInvalidoException(
                "Não é possível associar um plano vencido ou inativo, verifique seu plano");}

        this.planoSaude = planoSaude;}
    
    public void removerPlanoSaude() {
        this.planoSaude = null;}
    
    public void atualizarDadosPaciente(String nome, String telefone,
                                       String email, String dataNascimento,
                                       String endereco) {

        validarCampo(dataNascimento, "Data de nascimento", false);
        validarCampo(endereco, "Endereço", false);

        super.atualizarDados(nome, telefone, email);

        this.dataNascimento = dataNascimento;
        this.endereco = endereco;}
}
