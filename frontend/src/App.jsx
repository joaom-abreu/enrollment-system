import { Route, Routes } from "react-router-dom";
import HomeRedirect from "./components/HomeRedirect";
import Layout from "./components/Layout/Layout";
import ProtectedRoute from "./components/ProtectedRoute";
import { ROLES } from "./constants/roles";
import BillingPage from "./pages/BillingPage";
import CoursesPage from "./pages/CoursesPage";
import CurriculaPage from "./pages/CurriculaPage";
import CurriculumDetailPage from "./pages/CurriculumDetailPage";
import DisciplinesPage from "./pages/DisciplinesPage";
import EnrollmentPage from "./pages/EnrollmentPage";
import LoginPage from "./pages/LoginPage";
import MyEnrollmentsPage from "./pages/MyEnrollmentsPage";
import NotFoundPage from "./pages/NotFoundPage";
import ProfessorOfferingsPage from "./pages/ProfessorOfferingsPage";
import ProfessorsPage from "./pages/ProfessorsPage";
import RosterPage from "./pages/RosterPage";
import StudentsPage from "./pages/StudentsPage";

function App() {
  return (
    <Routes>
      <Route element={<Layout />}>
        <Route path="/login" element={<LoginPage />} />
        <Route element={<ProtectedRoute />}>
          <Route path="/" element={<HomeRedirect />} />
        </Route>
        <Route element={<ProtectedRoute roles={[ROLES.STUDENT]} />}>
          <Route path="/matricula" element={<EnrollmentPage />} />
          <Route path="/minhas-matriculas" element={<MyEnrollmentsPage />} />
        </Route>
        <Route element={<ProtectedRoute roles={[ROLES.PROFESSOR]} />}>
          <Route path="/turmas" element={<ProfessorOfferingsPage />} />
        </Route>
        <Route element={<ProtectedRoute roles={[ROLES.PROFESSOR, ROLES.SECRETARY]} />}>
          <Route path="/turmas/:curriculumId/:disciplineId" element={<RosterPage />} />
        </Route>
        <Route element={<ProtectedRoute roles={[ROLES.SECRETARY]} />}>
          <Route path="/cursos" element={<CoursesPage />} />
          <Route path="/disciplinas" element={<DisciplinesPage />} />
          <Route path="/professores" element={<ProfessorsPage />} />
          <Route path="/alunos" element={<StudentsPage />} />
          <Route path="/curriculos" element={<CurriculaPage />} />
          <Route path="/curriculos/:id" element={<CurriculumDetailPage />} />
          <Route path="/cobrancas" element={<BillingPage />} />
        </Route>
        <Route path="*" element={<NotFoundPage />} />
      </Route>
    </Routes>
  );
}

export default App;
