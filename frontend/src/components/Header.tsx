import { Link, useLocation } from "react-router-dom";
import { Clock, MapPin, Phone, Users } from "lucide-react";
import { Button } from "@/components/ui/button";

const Header = () => {
  const location = useLocation();
  const isPatientsPage = location.pathname === "/";

  return (
    <header className="bg-white shadow-sm border-b">
      <div className="container mx-auto px-4">
        <div className="flex items-center justify-between py-2 text-sm text-muted-foreground border-b">
          <div className="flex flex-wrap items-center gap-x-6 gap-y-1">
            <div className="flex items-center gap-2">
              <Phone className="h-4 w-4" />
              <span>(555) 123-4567</span>
            </div>
            <div className="flex items-center gap-2">
              <MapPin className="h-4 w-4" />
              <span>123 Health St, Medical District</span>
            </div>
            <div className="flex items-center gap-2">
              <Clock className="h-4 w-4" />
              <span>Mon-Sat: 8AM-10PM</span>
            </div>
          </div>
        </div>

        <div className="flex items-center justify-between py-3 gap-4">
          <div className="flex items-center gap-3">
            <div className="h-12 w-12 bg-primary rounded-full flex items-center justify-center">
              <span className="text-primary-foreground font-bold text-xl">I</span>
            </div>
            <div>
              <h1 className="text-3xl lg:text-4xl font-bold text-primary">
                Insta Pharma
              </h1>
              <p className="text-sm text-muted-foreground">
                Patient management portal
              </p>
            </div>
          </div>

          <nav className="flex items-center gap-3">
            <Button asChild variant={isPatientsPage ? "default" : "outline"} size="sm">
              <Link to="/">
                <Users className="h-4 w-4" />
                Patients
              </Link>
            </Button>
          </nav>
        </div>
      </div>
    </header>
  );
};

export default Header;
