import { useState } from 'react';
import { Link } from 'react-router-dom';
import Aviso from '../components/Aviso';
import { mensagemDoErro } from '../services/api';
import { nomeDoIdioma, nomesDosAutores } from '../services/formato';
import { adicionarLivro, buscarNoCatalogo } from '../services/livroService';
import type { LivroEncontrado, ResultadoBusca } from '../types';

export default function Adicionar() {
  const [titulo, setTitulo] = useState('');
  const [resultado, setResultado] = useState<ResultadoBusca | null>(null);
  const [adicionados, setAdicionados] = useState<string[]>([]);
  const [ocupado, setOcupado] = useState('');
  const [erro, setErro] = useState('');

  const buscar = async (e: React.FormEvent) => {
    e.preventDefault();
    setErro('');
    setResultado(null);
    setOcupado('busca');
    try {
      setResultado(await buscarNoCatalogo(titulo));
    } catch (falha) {
      setErro(mensagemDoErro(falha));
    } finally {
      setOcupado('');
    }
  };

  const adicionar = async (livro: LivroEncontrado) => {
    setErro('');
    setOcupado(livro.codigo);
    try {
      await adicionarLivro(livro);
      setAdicionados([...adicionados, livro.codigo]);
    } catch (falha) {
      setErro(mensagemDoErro(falha));
    } finally {
      setOcupado('');
    }
  };

  return (
    <div className="adicionar">
      <h1>Encontre um livro para a estante</h1>
      <form className="busca" role="search" onSubmit={buscar}>
        <div className="campo">
          <label htmlFor="titulo">Título</label>
          <input id="titulo" type="search" required minLength={2} value={titulo} onChange={(e) => setTitulo(e.target.value)} />
        </div>
        <button className="botao botao-principal" disabled={ocupado !== ''}>Procurar</button>
      </form>

      {ocupado === 'busca' && <Aviso>Procurando no catálogo. Pode levar alguns segundos…</Aviso>}
      {erro && <Aviso tipo="erro">{erro}</Aviso>}
      {resultado?.livros.length === 0 && <Aviso>Nenhum livro com esse título. Tente o título original.</Aviso>}
      {resultado?.fonte === 'OPEN_LIBRARY' && resultado.livros.length > 0 && (
        <Aviso>A Gutendex não respondeu. Estes resultados são da Open Library.</Aviso>
      )}

      <ul className="resultados">
        {resultado?.livros.map((livro) => (
          <li key={livro.codigo}>
            <div>
              <h2>{livro.titulo}</h2>
              <p>{nomesDosAutores(livro.autores)}</p>
              <p>{livro.idiomas.map(nomeDoIdioma).join(', ')}</p>
            </div>
            {adicionados.includes(livro.codigo) ? (
              <Link to="/" className="na-estante">Ver na estante</Link>
            ) : (
              <button className="botao" disabled={ocupado !== ''} onClick={() => adicionar(livro)}>
                {ocupado === livro.codigo ? 'Colocando…' : 'Colocar na estante'}
              </button>
            )}
          </li>
        ))}
      </ul>
    </div>
  );
}
