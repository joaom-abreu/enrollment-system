import styles from "./Logo.module.css";

function Logo() {
  return (
    <span className={styles.logo}>
      <img src="/logo.svg" alt="" className={styles.mark} />
      <span className={styles.name}>Sistema de Matrículas</span>
    </span>
  );
}

export default Logo;
