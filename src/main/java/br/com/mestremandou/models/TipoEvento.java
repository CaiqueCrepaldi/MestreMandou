package br.com.mestremandou.models;

public enum TipoEvento {
    PVP("PvP na Arena"),
    CORRIDA("Corrida"),
    SPLEEF("Spleef"),
    QUIZ("Quiz do Mestre"),
    SOBREVIVENCIA("Sobrevivência");

    private final String nome;
    TipoEvento(String nome) { this.nome = nome; }
    public String getNome() { return nome; }

    public static TipoEvento fromString(String s) {
        for (TipoEvento t : values())
            if (t.name().equalsIgnoreCase(s)) return t;
        return PVP;
    }
}