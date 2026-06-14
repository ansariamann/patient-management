import { QueryClient, QueryClientProvider } from "@tanstack/react-query";
import { BrowserRouter, Route, Routes } from "react-router-dom";
import { Toaster as Sonner } from "@/components/ui/sonner";
import PatientsPage from "@/pages/PatientsPage";

const queryClient = new QueryClient();

const App = () => (
  <QueryClientProvider client={queryClient}>
    <Sonner richColors position="top-right" />
    <BrowserRouter>
      <Routes>
        <Route path="/" element={<PatientsPage />} />
      </Routes>
    </BrowserRouter>
  </QueryClientProvider>
);

export default App;
