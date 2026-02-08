import api from './api';

const CLIENT_URL = '/clients';

const ClientService = {
  getProfile: async () => {
    const response = await api.get(`${CLIENT_URL}/profile`);
    return response.data;
  },

  updateProfile: async (profileData) => {
    const response = await api.put(`${CLIENT_URL}/profile`, profileData);
    return response.data;
  },

  getClient: async (id) => {
    const response = await api.get(`${CLIENT_URL}/${id}`);
    return response.data;
  },

  updateClient: async (id, clientData) => {
    const response = await api.put(`${CLIENT_URL}/${id}`, clientData);
    return response.data;
  }
};

export default ClientService;
