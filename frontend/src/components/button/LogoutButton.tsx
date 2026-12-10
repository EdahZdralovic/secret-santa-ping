import { useNavigate } from 'react-router-dom'
import { logout } from '../../services/AuthServices'
import ReusableButton from './ReusableButton.tsx'

export default function LogoutButton() {
  const navigate = useNavigate();
  
  const handleLogout = () => {
    logout(); // Removes JWT from localStorage
    navigate("/login", { replace: true }); // Redirects to login
  };
  
  return (
    <ReusableButton variant="outline" onClick={handleLogout}>
    Logout
    </ReusableButton>
);
}