
// Mock notification service
const NotificationService = {
  getNotifications: async () => {
    return [
      { id: 1, message: "Bienvenue sur notre plateforme !", read: false, date: new Date().toISOString() },
      { id: 2, message: "Promo: -20% sur les concerts !", read: true, date: new Date(Date.now() - 86400000).toISOString() }
    ];
  },
  markAsRead: async (id) => {
    console.log(`Notification ${id} marked as read`);
  }
};

export default NotificationService;
