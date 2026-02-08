import jsPDF from 'jspdf';
import 'jspdf-autotable';

const PdfService = {
  exportReservations: (reservations) => {
    const doc = new jsPDF();
    
    // Title
    doc.setFontSize(18);
    doc.text('Historique des Réservations', 14, 20);
    
    // Date
    doc.setFontSize(10);
    doc.text(`Généré le: ${new Date().toLocaleDateString('fr-FR')}`, 14, 28);
    
    // Statistics
    const totalReservations = reservations.length;
    const totalSpent = reservations
      .filter(r => r.status !== 'CANCELLED')
      .reduce((sum, r) => sum + (r.prixTotal || 0), 0);
    const activeReservations = reservations.filter(r => 
      ['CONFIRMED', 'PENDING'].includes(r.status)
    ).length;
    
    doc.setFontSize(11);
    doc.text(`Total Réservations: ${totalReservations}`, 14, 36);
    doc.text(`Dépenses Totales: ${totalSpent.toFixed(2)} €`, 14, 42);
    doc.text(`Réservations Actives: ${activeReservations}`, 14, 48);
    
    // Table
    const tableData = reservations.map(res => [
      new Date(res.createdAt || res.dateReservation).toLocaleDateString('fr-FR'),
      res.eventTitle || `Event #${res.eventId}`,
      res.nombrePlaces.toString(),
      `${res.prixTotal} €`,
      res.status
    ]);
    
    doc.autoTable({
      startY: 55,
      head: [['Date', 'Événement', 'Places', 'Prix', 'Statut']],
      body: tableData,
      theme: 'striped',
      headStyles: { fillColor: [79, 70, 229] }, // Indigo color
      styles: { fontSize: 9 },
      columnStyles: {
        0: { cellWidth: 30 },
        1: { cellWidth: 60 },
        2: { cellWidth: 20 },
        3: { cellWidth: 25 },
        4: { cellWidth: 30 }
      }
    });
    
    // Save
    doc.save(`reservations_${new Date().toISOString().split('T')[0]}.pdf`);
  }
};

export default PdfService;
