package br.com.alura.challenge_LiterAlura.dto;

public record AutorEncontrado(String nome, Integer anoNascimento, Integer anoFalecimento) {

    /** As fontes mandam "Austen, Jane". Aqui vira "Jane Austen", igual para todas. */
    public AutorEncontrado {
        String[] partes = nome.split(", ");
        if (partes.length == 2) nome = partes[1] + " " + partes[0];
    }
}
