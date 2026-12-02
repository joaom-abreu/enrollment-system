import { Navigate, Route, Routes } from "react-router-dom";
import Layout from "./components/Layout/Layout";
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
        <Route path="/" element={<Navigate to="/login" replace />} />
        <Route path="/login" element={<LoginPage />} />
        <Route path="/matricula" element={<EnrollmentPage />} />
        <Route path="/minhas-matriculas" element={<MyEnrollmentsPage />} />
        <Route path="/turmas" element={<ProfessorOfferingsPage />} />
        <Route path="/turmas/:curriculumId/:disciplineId" element={<RosterPage />} />
        <Route path="/cursos" element={<CoursesPage />} />
        <Route path="/disciplinas" element={<DisciplinesPage />} />
        <Route path="/professores" element={<ProfessorsPage />} />
        <Route path="/alunos" element={<StudentsPage />} />
        <Route path="/curriculos" element={<CurriculaPage />} />
        <Route path="/curriculos/:id" element={<CurriculumDetailPage />} />
        <Route path="/cobrancas" element={<BillingPage />} />
        <Route path="*" element={<NotFoundPage />} />
      </Route>
    </Routes>
  );
}

export default App;
