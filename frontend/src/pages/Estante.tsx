import { useCallback, useEffect, useState } from 'react';
import { Link } from 'react-router-dom';
import Aviso from '../components/Aviso';
import Ficha from '../components/Ficha';
import Lombada from '../components/Lombada';
import { mensagemDoErro } from '../services/api';
import { nomeDoIdioma } from '../services/formato';
import { listarIdiomas, listarLivros, removerLivro } from '../services/livroService';
import type { Livro } from '../types';

export default function Estante() {
  const [livros, setLivros] = useState<Livro[] | null>(null);
  const [idiomas, setIdiomas] = useState<string[]>([]);
  const [texto, setTexto] = useState('');
  const [idioma, setIdioma] = useState('');
  const [abertoId, setAbertoId] = useState<number | null>(null);
  const [erro, setErro] = useState('');

  const carregar = useCallback(async () => {
    try {
      const [encontrados, siglas] = await Promise.all([listarLivros(texto, idioma), listarIdiomas()]);
      setLivros(encontrados);
      setIdiomas(siglas);
      setErro('');
    } catch (e) {
      setErro(mensagemDoErro(e));
    }
  }, [texto, idioma]);

  // Espera a pessoa parar de digitar antes de consultar
  useEffect(() => {
    const espera = setTimeout(carregar, 250);
    return () => clearTimeout(espera);
  }, [carregar]);

  const aberto = livros?.find((livro) => livro.id === abertoId) ?? livros?.[0];

  const remover = async (livro: Livro) => {
    if (!window.confirm(`Tirar "${livro.titulo}" da estante?`)) return;
    try {
      await removerLivro(livro.id);
      await carregar();
    } catch (e) {
      setErro(mensagemDoErro(e));
    }
  };

  return (
    <>
      <div className="cabeca">
        <h1>Clássicos para ler de graça</h1>
        <div className="filtros">
          <div className="campo">
            <label htmlFor="texto">Título ou autor</label>
            <input id="texto" type="search" value={texto} onChange={(e) => setTexto(e.target.value)} />
          </div>
          <div className="campo">
            <label htmlFor="idioma">Idioma</label>
            <select id="idioma" value={idioma} onChange={(e) => setIdioma(e.target.value)}>
              <option value="">Todos</option>
              {idiomas.map((sigla) => <option key={sigla} value={sigla}>{nomeDoIdioma(sigla)}</option>)}
            </select>
          </div>
        </div>
      </div>

      {erro && <Aviso tipo="erro">{erro}</Aviso>}
      {!livros && !erro && <Aviso>Arrumando a estante…</Aviso>}
      {livros?.length === 0 && (
        <Aviso>Nenhum livro com esses filtros. <Link to="/adicionar">Procure no catálogo</Link> para adicionar.</Aviso>
      )}

      {livros && livros.length > 0 && (
        <div className="prateleira">
          {livros.map((livro) => (
            <Lombada key={livro.id} livro={livro} aberto={livro.id === aberto?.id} onAbrir={() => setAbertoId(livro.id)} />
          ))}
        </div>
      )}
      {aberto && <Ficha livro={aberto} onRemover={() => remover(aberto)} />}
    </>
  );
}
