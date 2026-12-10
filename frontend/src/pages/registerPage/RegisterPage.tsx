import AuthLayout from "../../components/auth/AuthLayout";
import AuthPageIntro from "../../components/auth/AuthPageIntro";
import RegisterForm from '../../components/auth/RegistrationForm.tsx'

export default function RegisterPage() {
  return (
    <AuthLayout>
      <div className="space-y-6">
        <AuthPageIntro
          eyebrow="Join the exchange"
          title="Create an account"
          description="Join your team and get ready for a little holiday surprise."
        />
        
        <RegisterForm />
      </div>
    </AuthLayout>
  );
}
