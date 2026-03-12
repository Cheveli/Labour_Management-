import { axiosClient } from "./axiosClient";

export const sendOtp = (email: string) =>
  axiosClient.post("/auth/api/auth/send-otp", { email });

export const verifyOtp = async (email: string, otp: string) => {
  const res = await axiosClient.post("/auth/api/auth/verify-otp", {
    email,
    otp,
  });
  const token = res.data.token as string;
  localStorage.setItem("jwt", token);
  return token;
};
