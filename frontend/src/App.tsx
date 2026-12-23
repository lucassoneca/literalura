import { BrowserRouter, Navigate, NavLink, Route, Routes } from 'react-router-dom';
import Adicionar from './pages/Adicionar';
import Autores from './pages/Autores';
import Estante from './pages/Estante';

export default function App() {
  return (
    <BrowserRouter>
      <header className="topo">
        <span className="marca">LiterAlura</span>
        <nav aria-label="Principal">
          <NavLink to="/" end>Estante</NavLink>
          <NavLink to="/autores">Autores</NavLink>
          <NavLink to="/adicionar">Adicionar</NavLink>
        </nav>
      </header>
      <main>
        <Routes>
          <Route path="/" element={<Estante />} />
          <Route path="/autores" element={<Autores />} />
          <Route path="/adicionar" element={<Adicionar />} />
          <Route path="*" element={<Navigate to="/" replace />} />
        </Routes>
      </main>
      <footer>
        Dados de <a href="https://gutendex.com">Gutendex</a> e <a href="https://openlibrary.org">Open Library</a>.{' '}
        <a href="/api/docs">Documentação da API</a>
      </footer>
    </BrowserRouter>
  );
}
