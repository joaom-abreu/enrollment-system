import { Link } from "react-router-dom";
import styles from "./Button.module.css";

function Button({ variant = "primary", to, type = "button", className, children, ...props }) {
  const classes = [styles.button, styles[variant], className].filter(Boolean).join(" ");

  if (to) {
    return (
      <Link to={to} className={classes} {...props}>
        {children}
      </Link>
    );
  }
  return (
    <button type={type} className={classes} {...props}>
      {children}
    </button>
  );
}

export default Button;
