export interface UserVO {
  id: number;
  username: string;
  nickname?: string;
  phone?: string;
  email?: string;
  avatar?: string;
  status: number;
}

export interface MenuVO {
  id: number;
  parentId: number;
  name: string;
  path?: string;
  component?: string;
  permCode?: string;
  type: number;
  sort: number;
  children: MenuVO[];
}

export interface UserDetailVO {
  user: UserVO;
  roles: string[];
  perms: string[];
  menus: MenuVO[];
}

export interface LoginVO {
  token: string;
  userDetail: UserDetailVO;
}

export interface UserRegisterDTO {
  username: string;
  password: string;
  nickname?: string;
  phone?: string;
  email?: string;
}

export interface UserLoginDTO {
  username: string;
  password: string;
}

export interface UserUpdateDTO {
  nickname?: string;
  phone?: string;
  email?: string;
  avatar?: string;
}

export interface UserPasswordDTO {
  oldPassword: string;
  newPassword: string;
}
