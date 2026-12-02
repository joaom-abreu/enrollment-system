import { Link, NavLink, Outlet, useNavigate } from "react-router-dom";
import { ROLE_LABELS, ROLES } from "../../constants/roles";
import { useAuth } from "../../hooks/useAuth";
import Button from "../Button/Button";
import Logo from "../Logo/Logo";
import styles from "./Layout.module.css";

const NAV_LINKS_BY_ROLE = {
  [ROLES.STUDENT]: [
    { to: "/matricula", label: "Matrícula" },
    { to: "/minhas-matriculas", label: "Minhas matrículas" },
  ],
  [ROLES.PROFESSOR]: [{ to: "/turmas", label: "Minhas turmas" }],
  [ROLES.SECRETARY]: [
    { to: "/curriculos", label: "Currículos" },
    { to: "/cursos", label: "Cursos" },
    { to: "/disciplinas", label: "Disciplinas" },
    { to: "/professores", label: "Professores" },
    { to: "/alunos", label: "Alunos" },
    { to: "/cobrancas", label: "Cobranças" },
  ],
};

function navLinkClass({ isActive }) {
  return isActive ? `${styles.navLink} ${styles.active}` : styles.navLink;
}

function Layout() {
  const { user, logout } = useAuth();
  const navigate = useNavigate();
  const navLinks = user ? NAV_LINKS_BY_ROLE[user.role] : [];

  function handleLogout() {
    logout();
    navigate("/login");
  }

  return (
    <>
      <header className={styles.header}>
        <div className={styles.headerContent}>
          <div className={styles.topBar}>
            <Link to="/" className={styles.brand}>
              <Logo />
            </Link>
            {user && (
              <div className={styles.userArea}>
                <span className={styles.userInfo}>
                  <span className={styles.userName}>{user.name}</span>
                  <span className={styles.userRole}>{ROLE_LABELS[user.role]}</span>
                </span>
                <Button variant="secondary" onClick={handleLogout}>
                  Sair
                </Button>
              </div>
            )}
          </div>
          {user && (
            <nav aria-label="Navegação principal">
              <ul className={styles.navList}>
                {navLinks.map((link) => (
                  <li key={link.to}>
                    <NavLink to={link.to} className={navLinkClass}>
                      {link.label}
                    </NavLink>
                  </li>
                ))}
              </ul>
            </nav>
          )}
        </div>
      </header>
      <main className={styles.main}>
        <Outlet />
      </main>
    </>
  );
}

export default Layout;
