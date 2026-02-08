import * as XLSX from 'xlsx';

const ExportService = {
  exportToCSV: (data, filename = 'export.csv') => {
    const worksheet = XLSX.utils.json_to_sheet(data);
    const csv = XLSX.utils.sheet_to_csv(worksheet);
    
    const blob = new Blob([csv], { type: 'text/csv;charset=utf-8;' });
    const link = document.createElement('a');
    const url = URL.createObjectURL(blob);
    
    link.setAttribute('href', url);
    link.setAttribute('download', filename);
    link.style.visibility = 'hidden';
    document.body.appendChild(link);
    link.click();
    document.body.removeChild(link);
  },

  exportToExcel: (data, filename = 'export.xlsx', sheetName = 'Data') => {
    const worksheet = XLSX.utils.json_to_sheet(data);
    const workbook = XLSX.utils.book_new();
    XLSX.utils.book_append_sheet(workbook, worksheet, sheetName);
    
    XLSX.writeFile(workbook, filename);
  },

  exportStatisticsToExcel: (stats, events) => {
    const workbook = XLSX.utils.book_new();
    
    // Summary sheet
    const summaryData = [
      { Metric: 'Total Événements', Value: stats.totalEvents || 0 },
      { Metric: 'Réservations Totales', Value: stats.totalReservations || 0 },
      { Metric: 'Revenu Total', Value: `${stats.totalRevenue || 0} €` }
    ];
    const summarySheet = XLSX.utils.json_to_sheet(summaryData);
    XLSX.utils.book_append_sheet(workbook, summarySheet, 'Résumé');
    
    // Events sheet
    if (events && events.length > 0) {
      const eventsData = events.map(e => ({
        Titre: e.titre,
        Date: new Date(e.dateDebut).toLocaleDateString('fr-FR'),
        Lieu: e.lieu,
        Catégorie: e.categorie,
        Prix: `${e.prix} €`,
        'Places Disponibles': e.placesDisponibles
      }));
      const eventsSheet = XLSX.utils.json_to_sheet(eventsData);
      XLSX.utils.book_append_sheet(workbook, eventsSheet, 'Événements');
    }
    
    // Top events sheet
    if (stats.topEvents && stats.topEvents.length > 0) {
      const topEventsData = stats.topEvents.map(e => ({
        Événement: e.name || e.titre,
        Réservations: e.reservations || 0,
        Revenu: `${e.revenue || 0} €`
      }));
      const topEventsSheet = XLSX.utils.json_to_sheet(topEventsData);
      XLSX.utils.book_append_sheet(workbook, topEventsSheet, 'Top Événements');
    }
    
    XLSX.writeFile(workbook, `statistiques_${new Date().toISOString().split('T')[0]}.xlsx`);
  }
};

export default ExportService;
