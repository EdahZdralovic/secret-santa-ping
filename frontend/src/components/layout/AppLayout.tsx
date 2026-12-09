import {Outlet} from "react-router-dom";
import Footer from "./Footer";

export default function AppLayout () {
    return (
        <div className="flex min-h-screen flex-col bg-gray-50">
            <main className="flex-1">
                <Outlet/>
            </main>
            <Footer/>
        </div>
    );
}
