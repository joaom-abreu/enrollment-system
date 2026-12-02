import { useState } from "react";
import { ROLES } from "../constants/roles";
import * as authService from "../services/authService";
import { clearSession, loadSession, saveSession } from "../services/authStorage";
import { AuthContext } from "./AuthContext";

function AuthProvider({ children }) {
  const [session, setSession] = useState(loadSession);

  async function login(username, password) {
    const newSession = await authService.login(username, password);
    saveSession(newSession);
    setSession(newSession);
  }

  function logout() {
    clearSession();
    setSession(null);
  }

  const user = session?.user ?? null;
  const value = {
    user,
    token: session?.token ?? null,
    isStudent: user?.role === ROLES.STUDENT,
    isProfessor: user?.role === ROLES.PROFESSOR,
    isSecretary: user?.role === ROLES.SECRETARY,
    login,
    logout,
  };

  return <AuthContext.Provider value={value}>{children}</AuthContext.Provider>;
}

export default AuthProvider;
