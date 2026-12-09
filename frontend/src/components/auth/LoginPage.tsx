import AuthLayout from "../../components/auth/AuthLayout";
import AuthPageIntro from "../../components/auth/AuthPageIntro";

export default function LoginPage() {
    return (
        <AuthLayout>
            <div className="space-y-8">
                <AuthPageIntro
                    eyebrow="Your gift exchange"
                    title="Welcome back"
                    description="Log in to find your groups and see who you're shopping for."
                />
            </div>
        </AuthLayout>
    );
}
