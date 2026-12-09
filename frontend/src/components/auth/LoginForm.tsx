import { useState } from "react";
import Input from "../ui/Input";
import PasswordInput from "../ui/PasswordInput";

export default function LoginForm() {
  const [email, setEmail] = useState("");
  const [password, setPassword] = useState("");
  
  return (
    <div className="space-y-5">
      <Input label="Email address" type="email" placeholder="you@example.com" value={email} onChange={setEmail} />
      <PasswordInput label="Password" placeholder="Enter your password" value={password} onChange={setPassword} />
    </div>
  );
}
