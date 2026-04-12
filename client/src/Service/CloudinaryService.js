import axios from 'axios';

export const uploadImage = async (file) => {
    // FormData ek tareeqa hai file ko API ke through bhejne ka
    const data = new FormData();
    data.append("file", file);
    data.append("upload_preset", import.meta.env.VITE_CLOUDINARY_UPLOAD_PRESET);
    data.append("cloud_name", import.meta.env.VITE_CLOUDINARY_CLOUD_NAME);

    try {
        const cloudName = import.meta.env.VITE_CLOUDINARY_CLOUD_NAME;
        const response = await axios.post(
            `https://api.cloudinary.com/v1_1/${cloudName}/image/upload`,
            data
        );
       
        return response.data.secure_url; 
    } catch (error) {
        console.error("Error uploading image to Cloudinary: ", error);
        return null;
    }
};