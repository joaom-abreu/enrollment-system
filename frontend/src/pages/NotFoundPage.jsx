import Button from "../components/Button/Button";

function NotFoundPage() {
  return (
    <section>
      <h1>Página não encontrada</h1>
      <p>O endereço acessado não existe.</p>
      <Button to="/" variant="secondary">
        Voltar para o início
      </Button>
    </section>
  );
}

export default NotFoundPage;
