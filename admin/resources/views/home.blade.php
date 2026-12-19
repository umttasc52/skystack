<!DOCTYPE html>
<html lang="en">
<head>
  <meta charset="UTF-8">
  <meta name="viewport" content="width=device-width, initial-scale=1.0">
  <meta http-equiv="X-UA-Compatible" content="ie=edge">
  <script src="https://cdn.tailwindcss.com"></script>
  <title>{{$data->title}}</title>
  <style>
      
      @media only screen  and (min-width:200px) and (max-width:575px)
      {
          .dlink{
              position:absolute;
              z-index:999;
              bottom:0;
              margin-bottom:-60px;
          }
      }
  </style>
</head>
<body>
  <div>
  <main class="">
    <div class="">
        <section class="header relative items-center flex h-screen my-12 md:py-10 md:my-0 " >
            <div class="container mx-auto px-4 my-16">
                <div class="items-center flex flex-col md:flex-row-reverse ">
                    <div class="w-full md:w-5/12 px-4 mr-auto ml-auto my-16 ">
                        <img class="max-w-full rounded-lg"
                            src="{{url('/images/'.$data->top_image)}}"
                        />
                    </div>
                    <div class="w-full md:w-6/12 px-4 mr-auto ml-auto">
                        <div class="pt-0 md:pt-25 relative">
                            <h2 class="font-semibold text-4xl text-gray-700">
                            {{$data->title}}
                            </h2>
                            <p class="mt-4 text-lg leading-relaxed text-gray-600 mb-12">
                            {{$data->description}}
                            </p>
                            <div class="dlink">
                                <div class="flex flex-wrap">
                                    <div class="w-6/12 md:w-5/12 p-2">
                                        <a href="{{($data->download_type =='0') ? $data->download_link : url('/images/'.$data->download_file)}}" target="_blank">
                                            <img 
                                            src="https://upload.wikimedia.org/wikipedia/commons/thumb/7/78/Google_Play_Store_badge_EN.svg/1200px-Google_Play_Store_badge_EN.svg.png"
                                            class="shadow rounded align-middle border-none " style=" width:450px;"/>
                                        </a>
                                    </div>
                                
                                </div>
                            </div>
                        </div>
                    </div>
                </div>
            </div>
        </section>
        <section class="mt-10 pb-20 py-10 relative bg-gray-200">
            <div class="-mt-20 top-0 bottom-auto left-0 right-0 w-full absolute"
                style="height: 80px; transform: translateZ(0px);">
                <svg class="absolute bottom-0 overflow-hidden" xmlns="http://www.w3.org/2000/svg"
                    preserveAspectRatio="none" version="1.1" viewBox="0 0 2560 100" x="0" y="0">
                    <polygon class="text-gray-200 fill-current" points="2560 0 2560 100 0 100"></polygon>
                </svg>
            </div>
            <div class="justify-center text-center flex flex-wrap py-8">
                <div class="w-full md:w-6/12 px-12 md:px-4"><h2 class="font-semibold text-4xl">{{$data->short_title}}</h2>
                    <p class="text-lg leading-relaxed mt-4 mb-4 text-gray-600">
                        {{$data->short_subtitle}}
                    </p>
                </div>
            </div>

            <div class="container mx-auto px-4 py-8">
                <div class="max-w-[1170px] border-solid-black items-center mx-auto flex flex-col md:flex-row">
                    <div class="w-full md:w-4/12 px-4 md:pt-0 my-0">
                        <img class="" src="{{url('/images/'.$data->slide_image1)}}"/>
                    </div>
                    <div class="w-full md:w-5/12 ml-auto mr-auto px-4">
                        <div class="md:pr-4">
                            <h3 class="text-3xl font-semibold">{{$data->slide_title1}}</h3>
                            <p class="mt-4 text-lg leading-relaxed text-gray-600">
                                {{$data->slide_desc1}}
                            </p>
                        </div>
                    </div>
                </div>
            </div>

            <div class="container mx-auto px-4 py-8">
                <div class="max-w-[1170px] items-center flex flex-col md:flex-row-reverse">
                    <div class="w-full md:w-4/12 mr-auto px-4 md:pt-0 my-0">
                        <img class="" src="{{url('/images/'.$data->slide_image2)}}"/>
                    </div>
                    <div class="w-full md:w-5/12 ml-auto mr-auto px-4">
                        <div class="md:pr-4">
                            <h3 class="text-3xl font-semibold">{{$data->slide_title2}}</h3>
                            <p class="mt-4 text-lg leading-relaxed text-gray-600">
                                {{$data->slide_desc2}}
                            </p>
                        </div>
                    </div>
                </div>
            </div>

            <div class="container mx-auto px-4 py-8">
                <div class="max-w-[1170px] items-center flex flex-col md:flex-row">
                    <div class="w-full md:w-4/12 mr-auto px-4 md:pt-0 my-0">
                        <img class="" src="{{url('/images/'.$data->slide_image3)}}"/>
                    </div>
                    <div class="w-full md:w-5/12 ml-auto mr-auto px-4">
                        <div class="md:pr-4">
                            <h3 class="text-3xl font-semibold"> {{$data->slide_title3}}</h3>
                            <p class="mt-4 text-lg leading-relaxed text-gray-600">
                                {{$data->slide_desc3}}
                            </p>
                        </div>
                    </div>
                </div>
            </div>
        </section>
    </div>
  </main>

    <footer class="relative bg-white pt-8 pb-6">
    <div
            class="max-w-[1170px] bottom-auto top-0 left-0 right-0 w-full absolute pointer-events-none overflow-hidden -mt-20"
            style="height: 80px; transform: translateZ(0px);"
    >
        <svg
                class="absolute bottom-0 overflow-hidden"
                xmlns="http://www.w3.org/2000/svg"
                preserveAspectRatio="none"
                version="1.1"
                viewBox="0 0 2560 100"
                x="0"
                y="0"
        >
            <polygon
                    class="text-white fill-current"
                    points="2560 0 2560 100 0 100"
            ></polygon>
        </svg>
    </div>
    <div class="container mx-auto px-4">
        <div class="flex flex-wrap">
            <div class="w-full md:w-4/12 px-4">
                <h4 class="text-3xl font-semibold">
                    {{$data->download_title}}</h4>
                <h5 class="text-lg mt-0 mb-2 text-gray-700">
                    {{$data->description}}
                </h5>
                <div class="flex flex-wrap justify-center">
                    <div class="w-3/12 md:w-4/12 p-1">
                        <a href="{{($data->download_type =='0') ? $data->download_link : url('/images/'.$data->download_file)}}" target="_blank" class=""> 
                            <img
                            src="https://upload.wikimedia.org/wikipedia/commons/thumb/7/78/Google_Play_Store_badge_EN.svg/1200px-Google_Play_Store_badge_EN.svg.png"
                            class="shadow rounded h-[60px]  border-none max-w-xs"/>
                        </a>
                    </div>
                </div>
            </div>
            <div class="w-full md:w-8/12 px-4">
                <div class="flex flex-wrap items-top mb-6">
                    <div class="w-full md:w-6/12 xl:w-6/12 pt-6 md:pt-0 md:px-4 ml-auto">
                        <span class="block uppercase text-gray-600 text-sm font-semibold mb-2">
                        Resouces
                        </span>
                        <ul class="list-unstyled">
                            @foreach($pages as $item)
                            <li>
                                <a class="text-gray-700 hover:text-gray-900 font-semibold block pb-2 text-sm" href="{{url('/page/'.$item->slug)}}" target="_blank">
                                    {{$item->title}}
                                </a>
                            </li>
                            @endforeach
                        
                        </ul>
                    </div>
                </div>
            </div>
        </div>
        <!-- <hr class="my-6 border-gray-400"> -->
        <div class="flex flex-wrap items-center md:justify-between justify-center">
            <div class="w-full md:w-4/12 px-4 mx-auto text-center">
                <div class="mt-6">
                    
                    @foreach($social as $item)
                    <a href="{{$item->url}}" target="_blank">
                        <img src="{{url('/images/'.$item->image)}}" width="35" hight="35" class="shadow-lg items-center justify-center align-center border-2 border-white rounded-full outline-none focus:outline-none mr-2 inline-block text-center"/>
                    </a>
                    @endforeach
                </div>
                <div class="text-sm text-gray-600 font-semibold py-1">
                    Copyright © {{date('Y')}}  {{$data->title}}
                </div>
            </div>
        </div>
    </div>
</footer>

  </div>
</body>
</html>