/*
 * Copyright 2018 JessYan
 *
 * Licensed under the Apache License, Version 2.0 (the "License");
 * you may not use this file except in compliance with the License.
 * You may obtain a copy of the License at
 *
 *      http://www.apache.org/licenses/LICENSE-2.0
 *
 * Unless required by applicable law or agreed to in writing, software
 * distributed under the License is distributed on an "AS IS" BASIS,
 * WITHOUT WARRANTIES OR CONDITIONS OF ANY KIND, either express or implied.
 * See the License for the specific language governing permissions and
 * limitations under the License.
 */
package com.quynhkuz.autosize.internal;

import android.app.Activity;

/**
 * ================================================
 * Mặc định AndroidAutoSize co giãn mọi module trong dự án, kể cả {@link Activity} của thư viện bên thứ ba
 * Nếu không muốn co giãn một trang, hãy cho {@link Activity} của trang đó implement interface này
 * Implement interface này nghĩa là không co giãn, mọi hiệu ứng co giãn đều bị hủy
 * <p>
 * Created by JessYan on 2018/8/9 09:54
 * ================================================
 */
public interface CancelAdapt {
}
