import { nomeDoIdioma, periodo } from '../services/formato';
import type { Livro } from '../types';

interface FichaProps {
  livro: Livro;
  onRemover: () => void;
}

/** Ficha do livro escolhido na estante. */
export default function Ficha({ livro, onRemover }: FichaProps) {
  return (
    <section className="ficha" aria-live="polite">
      <div>
        <h2>{livro.titulo}</h2>
        {livro.autores.map((autor) => <p key={autor.nome}>{autor.nome}, {periodo(autor)}</p>)}
      </div>
      <dl>
        <div><dt>Idioma</dt><dd>{livro.idiomas.map(nomeDoIdioma).join(', ') || 'Não informado'}</dd></div>
        {livro.downloads !== null && (
          <div><dt>Downloads</dt><dd className="numero">{livro.downloads.toLocaleString('pt-BR')}</dd></div>
        )}
      </dl>
      <div className="acoes">
        <a className="botao botao-principal" href={livro.link} target="_blank" rel="noreferrer">
          {livro.fonte === 'GUTENDEX' ? 'Ler no Projeto Gutenberg' : 'Ver na Open Library'}
        </a>
        <button className="botao-texto" onClick={onRemover}>Tirar da estante</button>
      </div>
    </section>
  );
}
