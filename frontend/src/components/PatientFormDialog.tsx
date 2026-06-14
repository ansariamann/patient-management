import { useEffect, useState } from "react";
import { Loader2 } from "lucide-react";
import { Button } from "@/components/ui/button";
import {
  Dialog,
  DialogContent,
  DialogDescription,
  DialogFooter,
  DialogHeader,
  DialogTitle,
} from "@/components/ui/dialog";
import { Input } from "@/components/ui/input";
import { Label } from "@/components/ui/label";
import type { Patient, PatientFormData } from "@/types/patient";

interface PatientFormDialogProps {
  open: boolean;
  onOpenChange: (open: boolean) => void;
  mode: "create" | "edit";
  patient?: Patient;
  onSubmit: (data: PatientFormData) => Promise<void>;
}

const emptyForm: PatientFormData = {
  name: "",
  email: "",
  address: "",
  dateOfBirth: "",
  registeredDate: "",
};

const PatientFormDialog = ({
  open,
  onOpenChange,
  mode,
  patient,
  onSubmit,
}: PatientFormDialogProps) => {
  const [form, setForm] = useState<PatientFormData>(emptyForm);
  const [error, setError] = useState<string | null>(null);
  const [isSubmitting, setIsSubmitting] = useState(false);

  useEffect(() => {
    if (!open) {
      return;
    }

    setError(null);

    if (mode === "edit" && patient) {
      setForm({
        name: patient.name,
        email: patient.email,
        address: patient.address,
        dateOfBirth: patient.dateOfBirth,
      });
      return;
    }

    setForm({
      ...emptyForm,
      registeredDate: new Date().toISOString().slice(0, 10),
    });
  }, [open, mode, patient]);

  const handleChange = (field: keyof PatientFormData, value: string) => {
    setForm((current) => ({ ...current, [field]: value }));
  };

  const handleSubmit = async (event: React.FormEvent) => {
    event.preventDefault();
    setError(null);
    setIsSubmitting(true);

    try {
      await onSubmit(form);
      onOpenChange(false);
    } catch (submitError) {
      setError(
        submitError instanceof Error ? submitError.message : "Something went wrong"
      );
    } finally {
      setIsSubmitting(false);
    }
  };

  return (
    <Dialog open={open} onOpenChange={onOpenChange}>
      <DialogContent className="sm:max-w-lg">
        <DialogHeader>
          <DialogTitle>
            {mode === "create" ? "Register new patient" : "Update patient"}
          </DialogTitle>
          <DialogDescription>
            {mode === "create"
              ? "Creates a patient record and triggers billing account setup."
              : "Update the patient details below."}
          </DialogDescription>
        </DialogHeader>

        <form onSubmit={handleSubmit} className="space-y-4">
          <div className="space-y-2">
            <Label htmlFor="name">Full name</Label>
            <Input
              id="name"
              value={form.name}
              onChange={(event) => handleChange("name", event.target.value)}
              placeholder="Jane Smith"
              required
            />
          </div>

          <div className="space-y-2">
            <Label htmlFor="email">Email</Label>
            <Input
              id="email"
              type="email"
              value={form.email}
              onChange={(event) => handleChange("email", event.target.value)}
              placeholder="jane.smith@example.com"
              required
            />
          </div>

          <div className="space-y-2">
            <Label htmlFor="address">Address</Label>
            <Input
              id="address"
              value={form.address}
              onChange={(event) => handleChange("address", event.target.value)}
              placeholder="456 Elm St, Shelbyville"
              required
            />
          </div>

          <div className="grid gap-4 sm:grid-cols-2">
            <div className="space-y-2">
              <Label htmlFor="dateOfBirth">Date of birth</Label>
              <Input
                id="dateOfBirth"
                type="date"
                value={form.dateOfBirth}
                onChange={(event) =>
                  handleChange("dateOfBirth", event.target.value)
                }
                required
              />
            </div>

            {mode === "create" && (
              <div className="space-y-2">
                <Label htmlFor="registeredDate">Registered date</Label>
                <Input
                  id="registeredDate"
                  type="date"
                  value={form.registeredDate ?? ""}
                  onChange={(event) =>
                    handleChange("registeredDate", event.target.value)
                  }
                  required
                />
              </div>
            )}
          </div>

          {error && (
            <p className="text-sm text-destructive" role="alert">
              {error}
            </p>
          )}

          <DialogFooter>
            <Button
              type="button"
              variant="outline"
              onClick={() => onOpenChange(false)}
              disabled={isSubmitting}
            >
              Cancel
            </Button>
            <Button type="submit" disabled={isSubmitting}>
              {isSubmitting && <Loader2 className="h-4 w-4 animate-spin" />}
              {mode === "create" ? "Create patient" : "Save changes"}
            </Button>
          </DialogFooter>
        </form>
      </DialogContent>
    </Dialog>
  );
};

export default PatientFormDialog;
