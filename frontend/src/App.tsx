import { Routes, Route } from "react-router-dom";

import AppLayout from "./components/layout/AppLayout";


function App() {
    return (
        <Routes>
            <Route element={<AppLayout />}>
            </Route>
        </Routes>
    );
}

export default App;
