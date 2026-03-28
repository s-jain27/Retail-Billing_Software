import axios from "axios";

export const addItem = async (item) => {
    console.log("Token from storage:", localStorage.getItem('token')); // Yahan check karo
    return await axios.post(`http://localhost:8081/api/v1.0/admin/items`, item, {
        headers: {
            'Authorization': `Bearer ${localStorage.getItem('token')}`, 
            
        }
    });
}

export const deleteItem = async (itemId) => {
    return await axios.delete(`http://localhost:8081/api/v1.0/admin/items/${itemId}`, {headers: {'Authorization': `Bearer ${localStorage.getItem('token')}`}});
}

export const fetchItems = async () => {
    return await axios.get('http://localhost:8081/api/v1.0/items', {headers: {'Authorization': `Bearer ${localStorage.getItem('token')}`}});
}