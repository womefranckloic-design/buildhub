import { createContext, useContext, useEffect, useState, useCallback } from "react";
import * as authApi from "../api/auth";

const AuthContext = createContext(null);

export function AuthProvider({ children }) {
  const [utilisateur, setUtilisateur] = useState(() => {
    const raw = localStorage.getItem("buildhub_user");
    return raw ? JSON.parse(raw) : null;
  });
  const [chargement, setChargement] = useState(false);

  useEffect(() => {
    if (utilisateur) {
      localStorage.setItem("buildhub_user", JSON.stringify(utilisateur));
    } else {
      localStorage.removeItem("buildhub_user");
    }
  }, [utilisateur]);

  const login = useCallback(async (email, motDePasse) => {
    setChargement(true);
    try {
      const data = await authApi.login({ email, motDePasse });
      localStorage.setItem("buildhub_token", data.token);
      setUtilisateur(data.utilisateur);
      return data;
    } finally {
      setChargement(false);
    }
  }, []);

  const register = useCallback(async (payload) => {
    setChargement(true);
    try {
      const data = await authApi.register(payload);
      localStorage.setItem("buildhub_token", data.token);
      setUtilisateur(data.utilisateur);
      return data;
    } finally {
      setChargement(false);
    }
  }, []);

  const logout = useCallback(() => {
    localStorage.removeItem("buildhub_token");
    setUtilisateur(null);
  }, []);

  const estConnecte = Boolean(utilisateur && localStorage.getItem("buildhub_token"));

  return (
    <AuthContext.Provider value={{ utilisateur, estConnecte, chargement, login, register, logout }}>
      {children}
    </AuthContext.Provider>
  );
}

export function useAuth() {
  const ctx = useContext(AuthContext);
  if (!ctx) throw new Error("useAuth doit etre utilise a l'interieur d'un AuthProvider");
  return ctx;
}
