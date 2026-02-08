import api from './api';

const OfferService = {
  // Get all offers
  getAllOffers: async (page = 0, size = 10) => {
    try {
      const response = await api.get(`/offers?page=${page}&size=${size}`);
      return response.data;
    } catch (error) {
      console.error('Error getting offers:', error);
      throw error;
    }
  },

  // Create offer
  createOffer: async (offerData) => {
    try {
      const response = await api.post('/offers', offerData);
      return response.data;
    } catch (error) {
      console.error('Error creating offer:', error);
      throw error;
    }
  },

  // Update offer
  updateOffer: async (id, offerData) => {
    try {
      const response = await api.put(`/offers/${id}`, offerData);
      return response.data;
    } catch (error) {
      console.error(`Error updating offer ${id}:`, error);
      throw error;
    }
  },

  // Delete offer
  deleteOffer: async (id) => {
    try {
      const response = await api.delete(`/offers/${id}`);
      return response.data;
    } catch (error) {
      console.error(`Error deleting offer ${id}:`, error);
      throw error;
    }
  },

  // Toggle offer status
  toggleOfferStatus: async (id) => {
    try {
      const response = await api.patch(`/offers/${id}/toggle-status`);
      return response.data;
    } catch (error) {
      console.error(`Error toggling offer ${id}:`, error);
      throw error;
    }
  }
};

export default OfferService;
