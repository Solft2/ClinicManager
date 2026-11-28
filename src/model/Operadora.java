package model;

public class Operadora {

    private String nome;
    private String cnpj;
    private String telefoneContato;
    private boolean ativa;

    public Operadora(String nome, String cnpj, String telefoneContato) {
        this.nome = nome;
        this.cnpj = cnpj;
        this.telefoneContato = telefoneContato;
        this.ativa = true;}

    public String getNome() {
        return nome;}

    public String getCnpj() {
        return cnpj;}

    public String getTelefoneContato() {
        return telefoneContato;}

    public boolean isAtiva() {
        return ativa;}

    public void atualizarDados(
            String nome,
            String telefoneContato) {

        this.nome = nome;
        this.telefoneContato = telefoneContato;}

    public void ativar() {
        this.ativa = true;}

    public void desativar() {
        this.ativa = false;}}
