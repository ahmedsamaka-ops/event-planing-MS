import api from './api';

const RESERVATION_URL = '/reservations';

const ReservationService = {
  createReservation: async (reservationData) => {
    const response = await api.post(RESERVATION_URL, reservationData);
    return response.data;
  },

  getReservation: async (id) => {
    const response = await api.get(`${RESERVATION_URL}/${id}`);
    return response.data;
  },

  confirmReservation: async (id) => {
    const response = await api.post(`${RESERVATION_URL}/${id}/confirm`);
    return response.data;
  },

  cancelReservation: async (id, reason) => {
    const response = await api.delete(`${RESERVATION_URL}/${id}`, {
      params: { reason }
    });
    return response.data;
  },

  getMyReservations: async (page = 0, size = 10) => {
    const response = await api.get(`${RESERVATION_URL}/my-reservations`, {
      params: { page, size }
    });
    return response.data;
  },

  updateReservation: async (id, reservationData) => {
    const response = await api.put(`${RESERVATION_URL}/${id}`, reservationData);
    return response.data;
  }
};

export default ReservationService;
