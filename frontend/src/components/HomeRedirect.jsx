import { Navigate } from "react-router-dom";
import { HOME_PATH_BY_ROLE } from "../constants/roles";
import { useAuth } from "../hooks/useAuth";

function HomeRedirect() {
  const { user } = useAuth();
  return <Navigate to={HOME_PATH_BY_ROLE[user.role]} replace />;
}

export default HomeRedirect;
