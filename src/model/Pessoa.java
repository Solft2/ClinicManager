package model;

import exceptions.DadoInvalidoException;

public abstract class Pessoa {

    private String nome;
    private String telefone;
    private String email;

    public Pessoa(String nome, String telefone, String email) {

        validarCampo(nome, "Nome", true);
        validarCampo(telefone, "Telefone", false);
        validarCampo(email, "Email", false);

        this.nome = nome;
        this.telefone = telefone;
        this.email = email;}

    protected static void validarCampo(
            String valor, String campo, boolean obrigatorio) {

        if (valor == null) {
            throw new DadoInvalidoException(
                "O campo " + campo + " não pode ser nulo.");}

        if (obrigatorio && valor.trim().isEmpty()) {
            throw new DadoInvalidoException(
                "O campo " + campo + " é obrigatório.");}

        if (valor.contains(";") ||
            valor.contains("\n") ||
            valor.contains("\r")) {

            throw new DadoInvalidoException(
                "O campo " + campo +
                " não pode conter ponto e vírgula ou quebra de linha.");}
    }

    public String getNome() {
        return nome;}

    public String getTelefone() {
        return telefone;}

    public String getEmail() {
        return email;}

    public void atualizarDados(String nome, String telefone, String email) {

        validarCampo(nome, "Nome", true);
        validarCampo(telefone, "Telefone", false);
        validarCampo(email, "Email", false);

        this.nome = nome;
        this.telefone = telefone;
        this.email = email;}
}
