import { Link, NavLink, Outlet } from "react-router-dom";
import Logo from "../Logo/Logo";
import styles from "./Layout.module.css";

const NAV_LINKS = [
  { to: "/matricula", label: "Matrícula" },
  { to: "/minhas-matriculas", label: "Minhas matrículas" },
  { to: "/turmas", label: "Turmas" },
  { to: "/curriculos", label: "Currículos" },
  { to: "/cursos", label: "Cursos" },
  { to: "/disciplinas", label: "Disciplinas" },
  { to: "/professores", label: "Professores" },
  { to: "/alunos", label: "Alunos" },
  { to: "/cobrancas", label: "Cobranças" },
];

function navLinkClass({ isActive }) {
  return isActive ? `${styles.navLink} ${styles.active}` : styles.navLink;
}

function Layout() {
  return (
    <>
      <header className={styles.header}>
        <div className={styles.headerContent}>
          <Link to="/" className={styles.brand}>
            <Logo />
          </Link>
          <nav aria-label="Navegação principal">
            <ul className={styles.navList}>
              {NAV_LINKS.map((link) => (
                <li key={link.to}>
                  <NavLink to={link.to} className={navLinkClass}>
                    {link.label}
                  </NavLink>
                </li>
              ))}
            </ul>
          </nav>
        </div>
      </header>
      <main className={styles.main}>
        <Outlet />
      </main>
    </>
  );
}

export default Layout;
