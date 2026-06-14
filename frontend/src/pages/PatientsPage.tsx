import { useState } from "react";
import { useMutation, useQuery, useQueryClient } from "@tanstack/react-query";
import { Plus, RefreshCw, Users } from "lucide-react";
import { toast } from "sonner";
import {
  createPatient,
  deletePatient,
  getPatients,
  updatePatient,
} from "@/api/patients";
import DeletePatientDialog from "@/components/DeletePatientDialog";
import Header from "@/components/Header";
import PatientFormDialog from "@/components/PatientFormDialog";
import PatientTable from "@/components/PatientTable";
import { Button } from "@/components/ui/button";
import {
  Card,
  CardContent,
  CardDescription,
  CardHeader,
  CardTitle,
} from "@/components/ui/card";
import type { Patient, PatientFormData } from "@/types/patient";

const PatientsPage = () => {
  const queryClient = useQueryClient();
  const [formOpen, setFormOpen] = useState(false);
  const [formMode, setFormMode] = useState<"create" | "edit">("create");
  const [selectedPatient, setSelectedPatient] = useState<Patient | undefined>();
  const [deleteOpen, setDeleteOpen] = useState(false);
  const [patientToDelete, setPatientToDelete] = useState<Patient | null>(null);

  const patientsQuery = useQuery({
    queryKey: ["patients"],
    queryFn: getPatients,
  });

  const createMutation = useMutation({
    mutationFn: createPatient,
    onSuccess: () => {
      toast.success("Patient registered successfully");
      void queryClient.invalidateQueries({ queryKey: ["patients"] });
    },
  });

  const updateMutation = useMutation({
    mutationFn: ({ id, data }: { id: string; data: PatientFormData }) =>
      updatePatient(id, data),
    onSuccess: () => {
      toast.success("Patient updated successfully");
      void queryClient.invalidateQueries({ queryKey: ["patients"] });
    },
  });

  const deleteMutation = useMutation({
    mutationFn: deletePatient,
    onSuccess: () => {
      toast.success("Patient deleted successfully");
      setDeleteOpen(false);
      setPatientToDelete(null);
      void queryClient.invalidateQueries({ queryKey: ["patients"] });
    },
    onError: (error: Error) => {
      toast.error(error.message);
    },
  });

  const openCreateDialog = () => {
    setFormMode("create");
    setSelectedPatient(undefined);
    setFormOpen(true);
  };

  const openEditDialog = (patient: Patient) => {
    setFormMode("edit");
    setSelectedPatient(patient);
    setFormOpen(true);
  };

  const openDeleteDialog = (patient: Patient) => {
    setPatientToDelete(patient);
    setDeleteOpen(true);
  };

  const handleFormSubmit = async (data: PatientFormData) => {
    if (formMode === "create") {
      await createMutation.mutateAsync(data);
      return;
    }

    if (!selectedPatient) {
      return;
    }

    await updateMutation.mutateAsync({ id: selectedPatient.id, data });
  };

  return (
    <div className="min-h-screen bg-background">
      <Header />

      <section className="bg-gradient-to-br from-blue-600 via-primary to-green-600 py-12">
        <div className="container mx-auto px-4">
          <div className="max-w-3xl space-y-3 text-white">
            <div className="inline-flex items-center gap-2 rounded-full bg-white/15 px-3 py-1 text-sm">
              <Users className="h-4 w-4" />
              Patient Management
            </div>
            <h2 className="text-3xl font-bold lg:text-4xl">
              Manage pharmacy patients in one place
            </h2>
            <p className="text-blue-100">
              Register patients, update records, and keep your clinic data in
              sync with the patient-service backend.
            </p>
          </div>
        </div>
      </section>

      <main className="container mx-auto px-4 py-8">
        <Card>
          <CardHeader className="flex flex-col gap-4 sm:flex-row sm:items-center sm:justify-between">
            <div>
              <CardTitle>Patients</CardTitle>
              <CardDescription>
                Connected to the patient-service API for create, read, update,
                and delete operations.
              </CardDescription>
            </div>
            <div className="flex flex-wrap gap-2">
              <Button
                variant="outline"
                onClick={() => void patientsQuery.refetch()}
                disabled={patientsQuery.isFetching}
              >
                <RefreshCw
                  className={`h-4 w-4 ${
                    patientsQuery.isFetching ? "animate-spin" : ""
                  }`}
                />
                Refresh
              </Button>
              <Button onClick={openCreateDialog}>
                <Plus className="h-4 w-4" />
                Add patient
              </Button>
            </div>
          </CardHeader>
          <CardContent>
            {patientsQuery.isError && (
              <div className="mb-4 rounded-lg border border-destructive/30 bg-destructive/5 px-4 py-3 text-sm text-destructive">
                {patientsQuery.error instanceof Error
                  ? patientsQuery.error.message
                  : "Failed to load patients. Make sure patient-service is running on port 4001."}
              </div>
            )}

            <PatientTable
              patients={patientsQuery.data ?? []}
              isLoading={patientsQuery.isLoading}
              onEdit={openEditDialog}
              onDelete={openDeleteDialog}
            />
          </CardContent>
        </Card>
      </main>

      <PatientFormDialog
        open={formOpen}
        onOpenChange={setFormOpen}
        mode={formMode}
        patient={selectedPatient}
        onSubmit={handleFormSubmit}
      />

      <DeletePatientDialog
        patient={patientToDelete}
        open={deleteOpen}
        onOpenChange={setDeleteOpen}
        isDeleting={deleteMutation.isPending}
        onConfirm={async () => {
          if (!patientToDelete) {
            return;
          }

          await deleteMutation.mutateAsync(patientToDelete.id);
        }}
      />
    </div>
  );
};

export default PatientsPage;
